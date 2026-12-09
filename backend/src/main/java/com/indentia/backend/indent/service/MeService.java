package com.indentia.backend.indent.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.indentia.backend.indent.access.AccessPolicy;
import com.indentia.backend.indent.access.Action;
import com.indentia.backend.indent.dto.MeResponse;
import com.indentia.backend.security.CurrentUser;

/** Builds the {@code GET /api/me} answer from the token and the permission matrix. */
@Service
public class MeService {

    private final AccessPolicy policy;

    public MeService(AccessPolicy policy) {
        this.policy = policy;
    }

    public MeResponse me(CurrentUser user) {
        List<String> actions =
                policy.allowedActions(user).stream().map(Action::code).toList();
        return new MeResponse(
                new MeResponse.User(user.email(), user.name(), List.of(user.role()), user.departmentId()), actions);
    }
}
