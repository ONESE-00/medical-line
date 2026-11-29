package com.apa.backend.preauth.service.impl;

import com.apa.backend.common.exception.IllegalTransitionException;
import com.apa.backend.common.exception.ResourceNotFoundException;
import com.apa.backend.member.entity.Member;
import com.apa.backend.member.enums.MemberStatus;
import com.apa.backend.member.enums.Scheme;
import com.apa.backend.member.repository.MemberRepository;
import com.apa.backend.preauth.dto.ChangeStatusRequest;
import com.apa.backend.preauth.dto.CreatePreAuthRequest;
import com.apa.backend.preauth.dto.PreAuthResponse;
import com.apa.backend.preauth.dto.UpdatePreAuthRequest;
import com.apa.backend.preauth.entity.PreAuthorization;
import com.apa.backend.preauth.enums.PreAuthStatus;
import com.apa.backend.preauth.repository.PreAuthorizationRepository;
import com.apa.backend.preauth.repository.specification.PreAuthorizationSpecifications;
import com.apa.backend.preauth.service.PreAuthorizationService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class PreAuthorizationServiceImpl implements PreAuthorizationService {

    /** Phase 1: the submitting provider is fixed (see BRD assumption). */
    private static final String DEFAULT_PROVIDER = "Nairobi Women's Hospital";

    /** Legal lifecycle transitions. Any pair not listed here is rejected with 409. */
    private static final Map<PreAuthStatus, Set<PreAuthStatus>> ALLOWED = Map.of(
            PreAuthStatus.PENDING, Set.of(PreAuthStatus.APPROVED, PreAuthStatus.DECLINED, PreAuthStatus.CANCELLED),
            PreAuthStatus.APPROVED, Set.of(PreAuthStatus.UTILISED, PreAuthStatus.CANCELLED),
            PreAuthStatus.DECLINED, Set.of(),
            PreAuthStatus.CANCELLED, Set.of(),
            PreAuthStatus.UTILISED, Set.of());

    private final PreAuthorizationRepository preAuthRepository;
    private final MemberRepository memberRepository;

    public PreAuthorizationServiceImpl(PreAuthorizationRepository preAuthRepository,
                                       MemberRepository memberRepository) {
        this.preAuthRepository = preAuthRepository;
        this.memberRepository = memberRepository;
    }

    @Override
    @Transactional
    public PreAuthResponse create(CreatePreAuthRequest request) {
        Member member = requireActiveMember(request.memberId());

        PreAuthorization p = new PreAuthorization();
        p.setPreAuthRef(nextRef());
        p.setMember(member);
        p.setProviderName(DEFAULT_PROVIDER);
        p.setProcedureCode(request.procedureCode());
        p.setProcedureDescription(request.procedureDescription());
        p.setDiagnosis(request.diagnosis());
        p.setRequestedAmount(request.requestedAmount());
        p.setRequestDate(request.requestDate());
        p.setStatus(PreAuthStatus.PENDING);

        return PreAuthResponse.from(preAuthRepository.save(p));
    }

    @Override
    public Page<PreAuthResponse> list(String search, PreAuthStatus status, Scheme scheme, Pageable pageable) {
        Specification<PreAuthorization> spec = Specification.allOf(
                PreAuthorizationSpecifications.search(search),
                PreAuthorizationSpecifications.hasStatus(status),
                PreAuthorizationSpecifications.hasScheme(scheme));
        return preAuthRepository.findAll(spec, pageable).map(PreAuthResponse::from);
    }

    @Override
    public PreAuthResponse get(UUID id) {
        return PreAuthResponse.from(findOrThrow(id));
    }

    @Override
    @Transactional
    public PreAuthResponse update(UUID id, UpdatePreAuthRequest request) {
        PreAuthorization p = findOrThrow(id);
        if (p.getStatus() != PreAuthStatus.PENDING) {
            throw new IllegalTransitionException(
                    "Only PENDING pre-authorizations can be edited (current status: " + p.getStatus() + ")");
        }
        Member member = requireActiveMember(request.memberId());

        p.setMember(member);
        p.setProcedureCode(request.procedureCode());
        p.setProcedureDescription(request.procedureDescription());
        p.setDiagnosis(request.diagnosis());
        p.setRequestedAmount(request.requestedAmount());
        p.setRequestDate(request.requestDate());

        return PreAuthResponse.from(preAuthRepository.save(p));
    }

    @Override
    @Transactional
    public PreAuthResponse changeStatus(UUID id, ChangeStatusRequest request) {
        PreAuthorization p = findOrThrow(id);
        PreAuthStatus current = p.getStatus();
        PreAuthStatus target = request.targetStatus();

        if (!ALLOWED.getOrDefault(current, Set.of()).contains(target)) {
            throw new IllegalTransitionException(
                    "Cannot transition pre-authorization from " + current + " to " + target);
        }

        switch (target) {
            case APPROVED -> approve(p, request.approvedAmount());
            case DECLINED -> decline(p, request.declineReason());
            case CANCELLED -> cancel(p);
            case UTILISED -> p.setStatus(PreAuthStatus.UTILISED);
            default -> throw new IllegalTransitionException("Unsupported target status: " + target);
        }

        return PreAuthResponse.from(preAuthRepository.save(p));
    }

    // --- transition handlers -------------------------------------------------

    private void approve(PreAuthorization p, BigDecimal approvedAmount) {
        if (approvedAmount == null || approvedAmount.signum() <= 0) {
            throw new IllegalArgumentException("Approved amount is required and must be greater than 0");
        }
        if (approvedAmount.compareTo(p.getRequestedAmount()) > 0) {
            throw new IllegalArgumentException("Approved amount cannot exceed the requested amount");
        }
        // Re-read the member inside the transaction; @Version makes a concurrent
        // approval fail rather than letting benefitUsed drift past the limit.
        Member member = p.getMember();
        BigDecimal remaining = member.getRemainingBenefit();
        if (approvedAmount.compareTo(remaining) > 0) {
            throw new IllegalArgumentException(
                    "Approved amount exceeds the member's remaining benefit (" + remaining + ")");
        }
        member.setBenefitUsed(member.getBenefitUsed().add(approvedAmount));
        memberRepository.save(member);

        p.setApprovedAmount(approvedAmount);
        p.setDeclineReason(null);
        p.setStatus(PreAuthStatus.APPROVED);
    }

    private void decline(PreAuthorization p, String declineReason) {
        if (declineReason == null || declineReason.trim().length() < 10) {
            throw new IllegalArgumentException("Decline reason is required and must be at least 10 characters");
        }
        p.setDeclineReason(declineReason.trim());
        p.setStatus(PreAuthStatus.DECLINED);
    }

    private void cancel(PreAuthorization p) {
        // Cancelling an APPROVED pre-auth releases the consumed benefit back.
        if (p.getStatus() == PreAuthStatus.APPROVED && p.getApprovedAmount() != null) {
            Member member = p.getMember();
            member.setBenefitUsed(member.getBenefitUsed().subtract(p.getApprovedAmount()));
            memberRepository.save(member);
        }
        p.setStatus(PreAuthStatus.CANCELLED);
    }

    // --- helpers -------------------------------------------------------------

    private Member requireActiveMember(UUID memberId) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found: " + memberId));
        if (member.getStatus() != MemberStatus.ACTIVE) {
            throw new IllegalArgumentException(
                    "Pre-authorization can only be created for an ACTIVE member (member is " + member.getStatus() + ")");
        }
        return member;
    }

    private PreAuthorization findOrThrow(UUID id) {
        return preAuthRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pre-authorization not found: " + id));
    }

    /** Generate PA-YYYY-NNNNN with a per-year sequence (YYYY = current year). */
    private String nextRef() {
        int year = LocalDate.now().getYear();
        String prefix = "PA-" + year + "-";
        long seq = preAuthRepository.countByPreAuthRefStartingWith(prefix) + 1;
        return String.format("%s%05d", prefix, seq);
    }
}
