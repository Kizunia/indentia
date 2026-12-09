package com.indentia.backend.common.exception;

/** Thrown when a domain or business rule is violated. Mapped to HTTP 400. */
public class BusinessRuleException extends RuntimeException {

    public BusinessRuleException(String message) {
        super(message);
    }
}
