package com.indentia.backend.indent.enums;

/**
 * Lifecycle status of an indent. Statuses are code, not data (docs/plan/reference/schema-mapping.md): the
 * database CHECK constraint allows exactly these two values.
 */
public enum IndentStatus {
    DRAFT("Draft", true),
    SUBMITTED("Submitted", false);

    private final String label;
    private final boolean editable;

    IndentStatus(String label, boolean editable) {
        this.label = label;
        this.editable = editable;
    }

    /** The name shown to users. */
    public String label() {
        return label;
    }

    /** Only a Draft can be changed or deleted; a Submitted indent is read-only for everyone. */
    public boolean isEditable() {
        return editable;
    }
}
