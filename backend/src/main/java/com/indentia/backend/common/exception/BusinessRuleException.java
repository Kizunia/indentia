package com.indentia.backend.common.exception;

import java.util.Map;

/**
 * A violated domain rule. Reaches the client as {@code VALIDATION_FAILED}; the message is logged, never sent.
 *
 * <p>Transitional: the domain services move to {@link AppException} with specific codes in Phase 2
 * (docs/plan/phases/phase-2-domain-services.md). New code should throw {@link AppException} directly.
 */
public class BusinessRuleException extends AppException {

    public BusinessRuleException(String message) {
        super(ErrorCode.VALIDATION_FAILED, Map.of(), message);
    }
}
