package com.apa.backend.preauth.service;

import com.apa.backend.member.enums.Scheme;
import com.apa.backend.preauth.dto.ChangeStatusRequest;
import com.apa.backend.preauth.dto.CreatePreAuthRequest;
import com.apa.backend.preauth.dto.PreAuthResponse;
import com.apa.backend.preauth.dto.UpdatePreAuthRequest;
import com.apa.backend.preauth.enums.PreAuthStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface PreAuthorizationService {

    PreAuthResponse create(CreatePreAuthRequest request);

    Page<PreAuthResponse> list(String search, PreAuthStatus status, Scheme scheme, Pageable pageable);

    PreAuthResponse get(UUID id);

    PreAuthResponse update(UUID id, UpdatePreAuthRequest request);

    PreAuthResponse changeStatus(UUID id, ChangeStatusRequest request);
}
