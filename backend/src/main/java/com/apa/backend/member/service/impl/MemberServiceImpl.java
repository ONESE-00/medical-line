package com.apa.backend.member.service.impl;

import com.apa.backend.common.exception.ResourceNotFoundException;
import com.apa.backend.member.dto.MemberResponse;
import com.apa.backend.member.enums.MemberStatus;
import com.apa.backend.member.enums.Scheme;
import com.apa.backend.member.repository.MemberRepository;
import com.apa.backend.member.repository.specification.MemberSpecifications;
import com.apa.backend.member.service.MemberService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class MemberServiceImpl implements MemberService {

    private final MemberRepository memberRepository;

    public MemberServiceImpl(MemberRepository memberRepository) {
        this.memberRepository = memberRepository;
    }

    @Override
    public Page<MemberResponse> list(String search, Scheme scheme, MemberStatus status, Pageable pageable) {
        Specification<com.apa.backend.member.entity.Member> spec = Specification
                .allOf(MemberSpecifications.search(search),
                        MemberSpecifications.hasScheme(scheme),
                        MemberSpecifications.hasStatus(status));
        return memberRepository.findAll(spec, pageable).map(MemberResponse::from);
    }

    @Override
    public MemberResponse get(UUID id) {
        return memberRepository.findById(id)
                .map(MemberResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found: " + id));
    }
}
