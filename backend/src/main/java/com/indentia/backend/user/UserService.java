package com.indentia.backend.user;

import java.util.Collection;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.indentia.backend.common.exception.AppException;
import com.indentia.backend.common.exception.ErrorCode;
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
                .orElseThrow(() -> new AppException(ErrorCode.NOT_FOUND));
        if (!principal.isEnabled()) {
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }
        return principal;
    }

    /**
     * Display names for creators, in one query: lower-case email to full name. A user without a name, or one that
     * no longer exists, is missing from the map; callers fall back to the email.
     */
    public Map<String, String> namesByEmail(Collection<String> emails) {
        if (emails.isEmpty()) {
            return Map.of();
        }
        Map<String, String> names = new HashMap<>();
        userRepository
                .findAllByEmailLowerIn(
                        emails.stream().map(e -> e.toLowerCase(Locale.ROOT)).toList())
                .stream()
                .filter(u -> u.getFullName() != null && !u.getFullName().isBlank())
                .forEach(u -> names.put(u.getEmail().toLowerCase(Locale.ROOT), u.getFullName()));
        return names;
    }

    public UserResponse getByEmail(String email) {
        return userRepository
                .findByEmailIgnoreCase(email)
                .map(UserResponse::from)
                .orElseThrow(() -> new AppException(ErrorCode.NOT_FOUND));
    }
}
