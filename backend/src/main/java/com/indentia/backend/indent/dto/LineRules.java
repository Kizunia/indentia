package com.indentia.backend.indent.dto;

/** Validation messages and patterns shared by the line requests (verbatim from the prototype schemas). */
final class LineRules {

    static final int TEXT_MAX = 16_383;
    static final String ITEM = "Select a valid item.";
    static final String DEPARTMENT = "Select a valid department.";
    static final String UNIT = "Select a valid unit.";
    static final String DATE = "Enter a valid required date.";
    static final String PURPOSE_LONG = "Purpose is too long.";
    static final String QUANTITY = "Enter a quantity greater than 0 (up to 3 decimal places).";
    /** Up to 12 integer and 3 decimal digits, not all zeros. */
    static final String QUANTITY_PATTERN = "(?!0+(\\.0+)?$)\\d{1,12}(\\.\\d{1,3})?";

    private LineRules() {}
}
