package com.indentia.backend.indent.dto;

/** Which input of the item picker is searching: the name box or the code box. No field means both. */
public enum ItemSearchField {
    NAME,
    CODE;

    /** Parses the {@code field} query parameter ({@code name} or {@code code}, any case); null means both. */
    public static ItemSearchField fromParam(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return switch (value.trim().toLowerCase()) {
            case "name" -> NAME;
            case "code" -> CODE;
            default ->
                throw com.indentia.backend.common.exception.AppException.validation("field", "Search by name or code.");
        };
    }
}
