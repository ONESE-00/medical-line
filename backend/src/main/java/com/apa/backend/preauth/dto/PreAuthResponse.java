package com.apa.backend.preauth.dto;

import com.apa.backend.member.entity.Member;
import com.apa.backend.member.enums.Scheme;
import com.apa.backend.preauth.entity.PreAuthorization;
import com.apa.backend.preauth.enums.PreAuthStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Read model for a pre-authorization. Member fields are flattened (the frontend
 * DataTable binds to flat rows), and member benefit context is included so the
 * detail/action view can show the cap without a second request.
 */
public record PreAuthResponse(
        UUID id,
        String preAuthRef,
        UUID memberId,
        String memberNumber,
        String memberFullName,
        Scheme memberScheme,
        BigDecimal memberAnnualBenefitLimit,
        BigDecimal memberRemainingBenefit,
        String providerName,
        String procedureCode,
        String procedureDescription,
        String diagnosis,
        BigDecimal requestedAmount,
        LocalDate requestDate,
        PreAuthStatus status,
        BigDecimal approvedAmount,
        String declineReason,
        Instant createdAt,
        Instant updatedAt
) {
    public static PreAuthResponse from(PreAuthorization p) {
        Member m = p.getMember();
        return new PreAuthResponse(
                p.getId(),
                p.getPreAuthRef(),
                m.getId(),
                m.getMemberNumber(),
                m.getFullName(),
                m.getScheme(),
                m.getAnnualBenefitLimit(),
                m.getRemainingBenefit(),
                p.getProviderName(),
                p.getProcedureCode(),
                p.getProcedureDescription(),
                p.getDiagnosis(),
                p.getRequestedAmount(),
                p.getRequestDate(),
                p.getStatus(),
                p.getApprovedAmount(),
                p.getDeclineReason(),
                p.getCreatedAt(),
                p.getUpdatedAt());
    }
}
