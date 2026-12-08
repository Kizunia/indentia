package com.indentia.backend.user;

/**
 * Application roles. Stored as plain text in {@code users.role}, so adding a role
 * only requires a new constant here (no database migration).
 */
public enum Role {
    ADMIN,
    USER,
    APPROVER,
    STORE_KEEPER;

    /** Spring Security authority name, e.g. {@code ROLE_ADMIN}. */
    public String authority() {
        return "ROLE_" + name();
    }
}
