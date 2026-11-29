package com.apa.backend.common.exception;

/** Thrown when creating something that already exists -> mapped to HTTP 409. */
public class DuplicateResourceException extends RuntimeException {
    public DuplicateResourceException(String message) {
        super(message);
    }
}
