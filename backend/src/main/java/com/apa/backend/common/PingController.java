package com.apa.backend.common;

import com.apa.backend.common.response.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Skeleton health endpoint proving the full response envelope + Swagger wiring.
 * Replace/augment with real entity controllers during the assessment.
 */
@RestController
@RequestMapping("/api/v1/ping")
public class PingController {

    @GetMapping
    public ApiResponse<Map<String, String>> ping() {
        return ApiResponse.success("API is up", Map.of("status", "ok"));
    }
}
