package com.indentia.backend.security;

/** Shared names used in tokens and security rules. */
public final class SecurityConstants {

    public static final String ROLE_CLAIM = "role";
    public static final String USER_ID_CLAIM = "uid";
    /** Display name of the user (the users table's full name, or the email when there is none). */
    public static final String NAME_CLAIM = "name";
    /** Department id of the user. Omitted from the token when the user has no department. */
    public static final String DEPARTMENT_CLAIM = "dept";

    public static final String AUTHORITY_PREFIX = "ROLE_";

    private SecurityConstants() {}
}
