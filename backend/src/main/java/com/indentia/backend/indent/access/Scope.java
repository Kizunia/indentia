package com.indentia.backend.indent.access;

/**
 * How far an action reaches, from nothing to everything: {@code NONE < OWN < DEPARTMENT < ALL}.
 * {@code CREATE} has no existing indent to measure against, so it is only ever {@code ALL} or {@code NONE}.
 */
public enum Scope {
    NONE,
    OWN,
    DEPARTMENT,
    ALL;

    /** The wider of two scopes, used when a user holds several roles. */
    public Scope widest(Scope other) {
        return other.ordinal() > ordinal() ? other : this;
    }
}
