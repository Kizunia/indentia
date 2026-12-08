package com.indentia.backend.auth;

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
        AppUserPrincipal principal = (AppUserPrincipal) authentication.getPrincipal();
        JwtTokenService.IssuedToken token = tokenService.issue(
                principal.email(), principal.role().name(), Map.of(SecurityConstants.USER_ID_CLAIM, principal.id()));
        return TokenResponse.bearer(token.value(), token.expiresAt());
    }

    public UserResponse currentUser(String email) {
        return userService.getByEmail(email);
    }
}
