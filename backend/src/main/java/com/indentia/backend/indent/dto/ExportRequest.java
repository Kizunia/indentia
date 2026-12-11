package com.indentia.backend.indent.dto;

import java.util.List;

import jakarta.validation.Valid;

/**
 * What to export: either an explicit selection ({@code indentNumbers}) or everything the filters match
 * ({@code mode: "filtered"} with {@code filters}). Exactly one of the two.
 */
public record ExportRequest(
        List<String> indentNumbers, String mode, @Valid IndentListQuery filters) {

    public static final String FILTERED = "filtered";

    public boolean isFiltered() {
        return FILTERED.equals(mode);
    }
}
