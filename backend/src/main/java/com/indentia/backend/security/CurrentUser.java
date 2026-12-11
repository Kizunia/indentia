package com.indentia.backend.security;

import org.springframework.lang.Nullable;
import org.springframework.security.oauth2.jwt.Jwt;

import com.indentia.backend.common.exception.AppException;
import com.indentia.backend.common.exception.ErrorCode;

/**
 * The signed-in user as the access token describes them. Controllers take it as a method parameter
 * (see {@link CurrentUserArgumentResolver}), so no code outside {@code security} reads JWT claims.
 *
 * <p>Built from the token alone: no database call per request. {@code role} stays a plain string because
 * {@code security} must not depend on a feature package; an unknown value simply grants nothing
 * (deny by default, see the access policy).
 *
 * @param id           the user's id ({@code uid} claim), or {@code null} if the token has none
 * @param email        the {@code sub} claim; also what an indent stores as {@code created_by}
 * @param name         the {@code name} claim, falling back to the email
 * @param role         the {@code role} claim
 * @param departmentId the {@code dept} claim, or {@code null} when the user has no department
 */
public record CurrentUser(
        @Nullable Long id,
        String email,
        String name,
        String role,
        @Nullable Long departmentId) {

    /** Reads the user out of a verified token. A token without a subject is not a valid session. */
    public static CurrentUser from(Jwt jwt) {
        String email = jwt.getSubject();
        if (email == null || email.isBlank()) {
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }
        String name = jwt.getClaimAsString(SecurityConstants.NAME_CLAIM);
        String role = jwt.getClaimAsString(SecurityConstants.ROLE_CLAIM);
        return new CurrentUser(
                numberClaim(jwt, SecurityConstants.USER_ID_CLAIM),
                email,
                name != null && !name.isBlank() ? name : email,
                role != null ? role : "",
                numberClaim(jwt, SecurityConstants.DEPARTMENT_CLAIM));
    }

    @Nullable
    private static Long numberClaim(Jwt jwt, String claim) {
        Object value = jwt.getClaim(claim);
        return value instanceof Number number ? number.longValue() : null;
    }
}
