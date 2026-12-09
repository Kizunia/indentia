package com.indentia.backend.user;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.indentia.backend.common.exception.AppException;
import com.indentia.backend.common.exception.ErrorCode;
import com.indentia.backend.common.exception.ResourceNotFoundException;
import com.indentia.backend.user.dto.UserResponse;

@Service
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * The sign-in view of an enabled user, for issuing a token without a password check (dev session only).
     * Throws NOT_FOUND for an unknown email and UNAUTHENTICATED for a disabled account.
     */
    public AppUserPrincipal getEnabledPrincipal(String email) {
        AppUserPrincipal principal = userRepository
                .findByEmailIgnoreCase(email)
                .map(AppUserPrincipal::from)
                .orElseThrow(() -> new ResourceNotFoundException("User", email));
        if (!principal.isEnabled()) {
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }
        return principal;
    }

    public UserResponse getByEmail(String email) {
        return userRepository
                .findByEmailIgnoreCase(email)
                .map(UserResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("User", email));
    }
}
