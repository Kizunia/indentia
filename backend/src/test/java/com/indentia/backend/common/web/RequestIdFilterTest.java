package com.indentia.backend.common.web;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RequestIdFilterTest {

    @Test
    void keepsASaneIncomingId() {
        assertThat(RequestIdFilter.resolve("abc-123_X.9")).isEqualTo("abc-123_X.9");
    }

    @Test
    void generatesAnIdWhenNoneIsSent() {
        assertThat(RequestIdFilter.resolve(null)).hasSize(36).contains("-");
    }

    @Test
    void replacesAnIdThatCouldInjectIntoTheLogs() {
        for (String bad : new String[] {"line\nbreak", "has space", "x".repeat(65), "", "semi;colon", "<script>"}) {
            assertThat(RequestIdFilter.resolve(bad)).as(bad).isNotEqualTo(bad).hasSize(36);
        }
    }
}
