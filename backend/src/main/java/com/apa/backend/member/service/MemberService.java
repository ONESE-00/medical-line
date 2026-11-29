package com.apa.backend.member.service;

import com.apa.backend.member.dto.MemberResponse;
import com.apa.backend.member.enums.MemberStatus;
import com.apa.backend.member.enums.Scheme;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface MemberService {

    Page<MemberResponse> list(String search, Scheme scheme, MemberStatus status, Pageable pageable);

    MemberResponse get(UUID id);
}
