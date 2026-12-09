package com.indentia.backend.indent.access;

/** What a user can try to do with indents. The {@link #code()} is the name the API and the UI use. */
public enum Action {
    VIEW("indent.view"),
    CREATE("indent.create"),
    EDIT("indent.edit"),
    SUBMIT("indent.submit"),
    DELETE("indent.delete"),
    EXPORT("indent.export"),
    PRINT("indent.print");

    private final String code;

    Action(String code) {
        this.code = code;
    }

    /** Stable external name, e.g. {@code indent.view} (the {@code actions} list of {@code GET /api/me}). */
    public String code() {
        return code;
    }
}
