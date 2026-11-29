package com.apa.backend.preauth.controller;

import com.apa.backend.common.response.ApiResponse;
import com.apa.backend.common.response.PageResponse;
import com.apa.backend.member.enums.Scheme;
import com.apa.backend.preauth.dto.ChangeStatusRequest;
import com.apa.backend.preauth.dto.CreatePreAuthRequest;
import com.apa.backend.preauth.dto.PreAuthResponse;
import com.apa.backend.preauth.dto.UpdatePreAuthRequest;
import com.apa.backend.preauth.enums.PreAuthStatus;
import com.apa.backend.preauth.service.PreAuthorizationService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * Pre-authorizations API: create, list (paginated + search + status/scheme
 * filters + sort), get, edit-while-PENDING, and the lifecycle transition.
 */
@RestController
@RequestMapping("/api/v1/pre-authorizations")
public class PreAuthorizationController {

    private final PreAuthorizationService service;

    public PreAuthorizationController(PreAuthorizationService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<PreAuthResponse>> create(
            @Valid @RequestBody CreatePreAuthRequest request) {
        PreAuthResponse created = service.create(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Pre-authorization created", created));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<PreAuthResponse>>> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) PreAuthStatus status,
            @RequestParam(required = false) Scheme scheme,
            @PageableDefault(size = 10, sort = "requestDate", direction = Sort.Direction.DESC) Pageable pageable) {
        Page<PreAuthResponse> page = service.list(search, status, scheme, pageable);
        return ResponseEntity.ok(ApiResponse.success(
                "Pre-authorizations retrieved", PageResponse.from(page, r -> r)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PreAuthResponse>> get(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success("Pre-authorization retrieved", service.get(id)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<PreAuthResponse>> update(
            @PathVariable UUID id, @Valid @RequestBody UpdatePreAuthRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Pre-authorization updated", service.update(id, request)));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<PreAuthResponse>> changeStatus(
            @PathVariable UUID id, @Valid @RequestBody ChangeStatusRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                "Pre-authorization status updated", service.changeStatus(id, request)));
    }
}
