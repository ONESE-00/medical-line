package com.apa.backend.member.controller;

import com.apa.backend.common.response.ApiResponse;
import com.apa.backend.common.response.PageResponse;
import com.apa.backend.member.dto.MemberResponse;
import com.apa.backend.member.enums.MemberStatus;
import com.apa.backend.member.enums.Scheme;
import com.apa.backend.member.service.MemberService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * Read-only members API: list (paginated + search + scheme/status filters) and
 * get-by-id. Members are seeded, not created via the API, so there is no POST.
 */
@RestController
@RequestMapping("/api/v1/members")
public class MemberController {

    private final MemberService memberService;

    public MemberController(MemberService memberService) {
        this.memberService = memberService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<MemberResponse>>> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Scheme scheme,
            @RequestParam(required = false) MemberStatus status,
            @PageableDefault(size = 10, sort = "memberNumber", direction = Sort.Direction.ASC) Pageable pageable) {
        Page<MemberResponse> page = memberService.list(search, scheme, status, pageable);
        return ResponseEntity.ok(ApiResponse.success(
                "Members retrieved", PageResponse.from(page, m -> m)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<MemberResponse>> get(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success("Member retrieved", memberService.get(id)));
    }
}
