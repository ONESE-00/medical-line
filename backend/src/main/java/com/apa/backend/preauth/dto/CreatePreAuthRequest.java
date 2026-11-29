package com.apa.backend.preauth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Create a pre-authorization. providerName is NOT accepted here — in Phase 1 the
 * submitting provider is fixed server-side (Nairobi Women's Hospital).
 */
public record CreatePreAuthRequest(
        @NotNull(message = "Member is required")
        UUID memberId,

        @NotBlank(message = "Procedure code is required")
        String procedureCode,

        @NotBlank(message = "Procedure description is required")
        @Size(min = 10, message = "Procedure description must be at least 10 characters")
        String procedureDescription,

        @NotBlank(message = "Diagnosis is required")
        String diagnosis,

        @NotNull(message = "Requested amount is required")
        @Positive(message = "Requested amount must be greater than 0")
        BigDecimal requestedAmount,

        @NotNull(message = "Request date is required")
        @PastOrPresent(message = "Request date cannot be in the future")
        LocalDate requestDate
) {
}
