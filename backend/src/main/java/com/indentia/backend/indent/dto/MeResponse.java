package com.indentia.backend.indent.dto;

import java.util.List;

/**
 * Who is signed in and what they may do: the actions are {@code indent.view}, {@code indent.create} and so on, so
 * the UI can show or hide menus and buttons. The server still checks every request.
 */
public record MeResponse(User user, List<String> actions) {

    /** @param id the email (also what an indent stores as its creator) */
    public record User(String id, String name, List<String> roles, Long departmentId) {}
}
