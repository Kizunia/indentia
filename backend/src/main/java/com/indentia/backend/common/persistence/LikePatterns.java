package com.indentia.backend.common.persistence;

import java.util.Locale;

/**
 * Builds {@code LIKE} patterns from user input so that {@code %}, {@code _} and {@code \} match themselves
 * (rule: search escapes wildcards). Use with {@link #ESCAPE} and compare lower-cased values.
 */
public final class LikePatterns {

    /** The escape character to pass to {@code CriteriaBuilder.like(..., escape)}. */
    public static final char ESCAPE = '\\';

    private LikePatterns() {}

    /** The term with the wildcard characters escaped. */
    public static String escape(String term) {
        return term.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }

    /** {@code %term%}, lower-cased: compare with {@code lower(column)}. */
    public static String contains(String term) {
        return "%" + escape(term.toLowerCase(Locale.ROOT)) + "%";
    }

    /** {@code term%}, lower-cased: compare with {@code lower(column)}. */
    public static String startsWith(String term) {
        return escape(term.toLowerCase(Locale.ROOT)) + "%";
    }
}
