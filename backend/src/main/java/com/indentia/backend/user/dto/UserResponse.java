package com.indentia.backend.user.dto;

import com.indentia.backend.user.Role;
import com.indentia.backend.user.User;

/** Public view of a user. Never exposes the password hash. */
public record UserResponse(Long id, String email, String fullName, Role role, Long departmentId) {

    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(), user.getEmail(), user.getFullName(), user.getRole(), user.getDepartmentId());
    }
}
