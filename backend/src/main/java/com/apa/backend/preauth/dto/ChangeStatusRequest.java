package com.apa.backend.preauth.dto;

import com.apa.backend.preauth.enums.PreAuthStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

/**
 * Drive a lifecycle transition. targetStatus is always required; the conditional
 * fields are validated in the service against the target:
 *  - APPROVED  requires approvedAmount (0 < amount <= requested & <= remaining)
 *  - DECLINED  requires declineReason (>= 10 chars)
 *  - CANCELLED / UTILISED need neither.
 */
public record ChangeStatusRequest(
        @NotNull(message = "Target status is required")
        PreAuthStatus targetStatus,

        @Positive(message = "Approved amount must be greater than 0")
        BigDecimal approvedAmount,

        String declineReason
) {
}
