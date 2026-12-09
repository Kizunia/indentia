package com.indentia.backend.auth;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import com.indentia.backend.auth.dto.LoginRequest;
import com.indentia.backend.auth.dto.TokenResponse;
import com.indentia.backend.security.JwtTokenService;
import com.indentia.backend.security.SecurityConstants;
import com.indentia.backend.user.AppUserPrincipal;
import com.indentia.backend.user.UserService;
import com.indentia.backend.user.dto.UserResponse;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenService tokenService;
    private final UserService userService;

    public AuthService(
            AuthenticationManager authenticationManager, JwtTokenService tokenService, UserService userService) {
        this.authenticationManager = authenticationManager;
        this.tokenService = tokenService;
        this.userService = userService;
    }

    /** Verifies credentials and issues an access token. Throws AuthenticationException on failure. */
    public TokenResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(request.email(), request.password()));
        return issueToken((AppUserPrincipal) authentication.getPrincipal());
    }

    /**
     * Issues an access token for a user already identified by other means. The claims are
     * {@code sub} = email, {@code role}, {@code uid}, {@code name} = full name (email when there is none) and
     * {@code dept} = department id (omitted when the user has none). Callers must have authenticated the user:
     * {@link #login} checks the password, the dev session endpoints are limited to the dev/test profiles.
     */
    public TokenResponse issueToken(AppUserPrincipal principal) {
        Map<String, Object> claims = new LinkedHashMap<>();
        claims.put(SecurityConstants.USER_ID_CLAIM, principal.id());
        claims.put(SecurityConstants.NAME_CLAIM, displayName(principal));
        if (principal.departmentId() != null) {
            claims.put(SecurityConstants.DEPARTMENT_CLAIM, principal.departmentId());
        }
        JwtTokenService.IssuedToken token =
                tokenService.issue(principal.email(), principal.role().name(), claims);
        return TokenResponse.bearer(token.value(), token.expiresAt());
    }

    private static String displayName(AppUserPrincipal principal) {
        String fullName = principal.fullName();
        return fullName != null && !fullName.isBlank() ? fullName : principal.email();
    }

    public UserResponse currentUser(String email) {
        return userService.getByEmail(email);
    }
}
