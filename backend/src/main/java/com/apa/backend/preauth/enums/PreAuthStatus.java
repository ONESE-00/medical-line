package com.apa.backend.preauth.enums;

/**
 * Pre-authorization lifecycle.
 * PENDING  -> APPROVED | DECLINED | CANCELLED
 * APPROVED -> UTILISED | CANCELLED
 * DECLINED, UTILISED, CANCELLED are terminal.
 */
public enum PreAuthStatus {
    PENDING,
    APPROVED,
    DECLINED,
    CANCELLED,
    UTILISED
}
