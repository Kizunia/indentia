package com.indentia.backend.auth.dev.dto;

import java.util.List;

/** The dev users to choose from and which one is signed in. */
public record DevSessionResponse(List<DevUserResponse> users, String currentUserId) {}
