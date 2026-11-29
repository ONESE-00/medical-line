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
 * Edit a pre-authorization's request details. Allowed ONLY while the pre-auth is
 * PENDING (enforced in the service, 409 otherwise). Same editable fields as create;
 * providerRef, status and provider are never changed here.
 */
public record UpdatePreAuthRequest(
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
