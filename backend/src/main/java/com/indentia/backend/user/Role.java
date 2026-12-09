package com.indentia.backend.user;

import java.util.Arrays;
import java.util.Optional;

/**
 * Application roles. Stored as plain text in {@code users.role}, so adding a role only requires a new
 * constant here (no database migration).
 *
 * <p>The first five are the prototype's roles and the only ones the permission matrix knows (ADR 0008).
 * {@code USER}, {@code APPROVER} and {@code STORE_KEEPER} are legacy: old rows still load, but the matrix
 * gives them nothing (deny by default).
 */
public enum Role {
    DEPARTMENT_EMPLOYEE,
    DEPARTMENT_HEAD,
    PURCHASE_EMPLOYEE,
    STORE_EMPLOYEE,
    ADMIN,

    // Legacy roles from before the prototype's role model. No matrix entries.
    USER,
    APPROVER,
    STORE_KEEPER;

    /** Spring Security authority name, e.g. {@code ROLE_ADMIN}. */
    public String authority() {
        return "ROLE_" + name();
    }

    /**
     * Finds a role by its exact name. Unlike {@link #valueOf(String)} it never throws, and it does not
     * ignore case: {@code "admin"} is not {@code ADMIN}, so a malformed token claim grants nothing.
     */
    public static Optional<Role> fromName(String name) {
        return Arrays.stream(values()).filter(role -> role.name().equals(name)).findFirst();
    }
}
