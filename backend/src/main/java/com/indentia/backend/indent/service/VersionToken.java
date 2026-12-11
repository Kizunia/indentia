package com.indentia.backend.indent.service;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

import com.indentia.backend.indent.entity.Indent;

/**
 * The optimistic-lock token of an indent: its {@code updated_at} as an ISO-8601 UTC string, always with six
 * fractional digits ({@code 2026-12-09T10:15:30.123456Z}). See ADR 0010. The API treats it as an opaque string.
 */
public final class VersionToken {

    private static final DateTimeFormatter FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSSSS'Z'").withZone(ZoneOffset.UTC);

    private VersionToken() {}

    public static String of(Indent indent) {
        return of(indent.getUpdatedAt());
    }

    public static String of(Instant updatedAt) {
        return FORMAT.format(updatedAt);
    }

    /** Does {@code token} (as a client sent it) name the indent's current version? */
    public static boolean matches(Indent indent, String token) {
        return token != null && token.trim().equals(of(indent));
    }
}
