package com.apa.backend.common.exception;

/**
 * Thrown when an operation is not legal for an entity's current state —
 * e.g. an illegal pre-auth lifecycle transition, or editing a non-PENDING
 * pre-auth. Mapped to HTTP 409 so the client can distinguish a state conflict
 * from a plain 400 field-validation error.
 */
public class IllegalTransitionException extends RuntimeException {
    public IllegalTransitionException(String message) {
        super(message);
    }
}
