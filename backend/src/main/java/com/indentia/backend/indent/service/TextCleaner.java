package com.indentia.backend.indent.service;

/** Normalises free text the way the prototype does: control characters out, trimmed, empty becomes null. */
final class TextCleaner {

    private TextCleaner() {}

    /** @return the cleaned text, or {@code null} when nothing is left */
    static String clean(String text) {
        if (text == null) {
            return null;
        }
        String cleaned = text.replaceAll("[\\p{Cc}&&[^\\n\\r\\t]]", "").trim();
        return cleaned.isEmpty() ? null : cleaned;
    }
}
