package com.indentia.backend.indent.service;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.indentia.backend.common.persistence.LikePatterns;
import com.indentia.backend.indent.entity.Department;
import com.indentia.backend.indent.entity.Indent;
import com.indentia.backend.indent.entity.IndentType;

import static org.assertj.core.api.Assertions.assertThat;

/** The pure helpers of the domain services (port of the prototype's services/pure tests). */
class DomainPureTest {

    private static Indent indent() {
        return new Indent(
                "IND-1",
                new IndentType("T"),
                LocalDate.of(2026, 12, 9),
                LocalTime.NOON,
                new Department("D", "D"),
                "a@ex.com",
                null);
    }

    @Test
    void likePatternsEscapeTheWildcardsAndTheEscapeCharacter() {
        assertThat(LikePatterns.escape("50%_off\\")).isEqualTo("50\\%\\_off\\\\");
        assertThat(LikePatterns.escape("plain")).isEqualTo("plain");
        assertThat(LikePatterns.contains("AbC")).isEqualTo("%abc%");
        assertThat(LikePatterns.startsWith("A_B")).isEqualTo("a\\_b%");
    }

    @Test
    void versionTokenHasSixFractionalDigitsEvenForRoundInstants() {
        assertThat(VersionToken.of(Instant.parse("2026-12-09T10:15:30Z"))).isEqualTo("2026-12-09T10:15:30.000000Z");
        assertThat(VersionToken.of(Instant.parse("2026-12-09T10:15:30.123456Z")))
                .isEqualTo("2026-12-09T10:15:30.123456Z");
        assertThat(VersionToken.of(Instant.parse("2026-12-09T10:15:30.5Z"))).isEqualTo("2026-12-09T10:15:30.500000Z");
    }

    @Test
    void markUpdatedCutsToMicrosecondsAndAlwaysMovesForward() {
        Indent indent = indent();
        indent.markUpdated(Instant.parse("2026-12-09T10:00:00.123456789Z"));
        assertThat(indent.getUpdatedAt()).isEqualTo(Instant.parse("2026-12-09T10:00:00.123456Z"));

        indent.markUpdated(Instant.parse("2026-12-09T10:00:00.123456789Z")); // same tick
        assertThat(indent.getUpdatedAt()).isEqualTo(Instant.parse("2026-12-09T10:00:00.123457Z"));

        indent.markUpdated(Instant.parse("2020-01-01T00:00:00Z")); // clock went backwards
        assertThat(indent.getUpdatedAt()).isEqualTo(Instant.parse("2026-12-09T10:00:00.123458Z"));

        indent.markUpdated(Instant.parse("2026-12-09T11:00:00Z"));
        assertThat(indent.getUpdatedAt()).isEqualTo(Instant.parse("2026-12-09T11:00:00Z"));
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', textBlock = """
            12.5   | 12.500
            1      | 1.000
            0.001  | 0.001
            999999999999 | 999999999999.000
            """)
    void quantitiesAreParsedToThreeDecimals(String text, String expected) {
        assertThat(IndentLineFactory.quantity(text)).isEqualByComparingTo(new BigDecimal(expected));
        assertThat(IndentLineFactory.quantity(text).scale()).isEqualTo(3);
    }

    @Test
    void textIsCleanedLikeThePrototype() {
        assertThat(TextCleaner.clean("  hello\u0007 world \n")).isEqualTo("hello world");
        assertThat(TextCleaner.clean("line1\nline2")).isEqualTo("line1\nline2");
        assertThat(TextCleaner.clean("   ")).isNull();
        assertThat(TextCleaner.clean(null)).isNull();
    }

    @Test
    void offsetPageableKeepsItsOffset() {
        var page = new OffsetPageable(9, 10, org.springframework.data.domain.Sort.unsorted());
        assertThat(page.getOffset()).isEqualTo(9);
        assertThat(page.getPageSize()).isEqualTo(10);
        assertThat(page.next().getOffset()).isEqualTo(19);
        assertThat(page.hasPrevious()).isTrue();
        assertThat(page.first().getOffset()).isZero();
    }
}
