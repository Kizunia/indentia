package com.indentia.backend.auth.dev;

import java.util.List;
import java.util.Map;

import org.springframework.context.annotation.Profile;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.indentia.backend.auth.AuthService;
import com.indentia.backend.auth.dev.dto.DevSessionResponse;
import com.indentia.backend.auth.dev.dto.DevUserResponse;
import com.indentia.backend.auth.dto.TokenResponse;
import com.indentia.backend.common.exception.AppException;
import com.indentia.backend.common.exception.ErrorCode;
import com.indentia.backend.user.UserService;
import com.indentia.backend.user.seed.DemoUser;
import com.indentia.backend.user.seed.DemoUsers;

/**
 * The dev "Signed in as" switcher (rule R6): lists the sample users and signs in as one of them without a
 * password. Exists only in the {@code dev} and {@code test} profiles, so under {@code prod} the endpoints
 * answer 404 and no password-less path exists at all.
 */
@Service
@Profile({"dev", "test"})
class DevSessionService {

    private final UserService userService;
    private final AuthService authService;

    DevSessionService(UserService userService, AuthService authService) {
        this.userService = userService;
        this.authService = authService;
    }

    /**
     * @param currentEmail the email of the caller's token, if the request had a valid one
     * @return the switcher entries and the id of the dev user signed in (the default when none or not a dev user)
     */
    DevSessionResponse describe(@Nullable String currentEmail) {
        List<DevUserResponse> users = DemoUsers.ALL.stream()
                .map(user -> new DevUserResponse(user.id(), user.label()))
                .toList();
        String currentId = currentEmail == null
                ? DemoUsers.DEFAULT_ID
                : DemoUsers.findByEmail(currentEmail).map(DemoUser::id).orElse(DemoUsers.DEFAULT_ID);
        return new DevSessionResponse(users, currentId);
    }

    /** Issues a token for the named sample user. An unknown id is a validation error on {@code userId}. */
    @Transactional(readOnly = true)
    TokenResponse signInAs(String userId) {
        DemoUser demo = DemoUsers.findById(userId)
                .orElseThrow(
                        () -> new AppException(ErrorCode.VALIDATION_FAILED, Map.of("userId", "Select a valid user.")));
        return authService.issueToken(userService.getEnabledPrincipal(demo.email()));
    }
}
