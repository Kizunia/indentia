package com.indentia.backend.common.exception;

import java.util.Map;

/**
 * A missing resource. Reaches the client as {@code NOT_FOUND}; the message is logged, never sent.
 *
 * <p>Transitional: replaced by {@link AppException} in Phase 2. New code should throw
 * {@code new AppException(ErrorCode.NOT_FOUND)}.
 */
public class ResourceNotFoundException extends AppException {

    public ResourceNotFoundException(String resource, Object id) {
        super(ErrorCode.NOT_FOUND, Map.of(), resource + " not found: " + id);
    }
}
