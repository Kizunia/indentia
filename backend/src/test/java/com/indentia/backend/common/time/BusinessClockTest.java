package com.indentia.backend.common.time;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;

import com.indentia.backend.config.IndentProperties;

import static org.assertj.core.api.Assertions.assertThat;

class BusinessClockTest {

    private static IndentProperties properties(String zone) {
        return new IndentProperties(zone, false, "IND-", 20, 500);
    }

    private static BusinessClock at(String utcInstant, String zone) {
        return new BusinessClock(Clock.fixed(Instant.parse(utcInstant), ZoneOffset.UTC), properties(zone));
    }

    @Test
    void usesTheBusinessZoneNotUtc() {
        // 20:30 UTC on 8 Dec is already 02:00 on 9 Dec in Kolkata (UTC+05:30): the date must roll over.
        BusinessClock clock = at("2026-12-08T20:30:45Z", "Asia/Kolkata");

        assertThat(clock.today()).isEqualTo(LocalDate.of(2026, 12, 9));
        assertThat(clock.nowTime()).isEqualTo(LocalTime.of(2, 0, 45));
    }

    @Test
    void theSameInstantIsAnotherDayInAnotherZone() {
        BusinessClock clock = at("2026-12-08T20:30:45Z", "America/Los_Angeles");

        assertThat(clock.today()).isEqualTo(LocalDate.of(2026, 12, 8));
        assertThat(clock.nowTime()).isEqualTo(LocalTime.of(12, 30, 45));
    }

    @Test
    void timeIsTruncatedToTheSecond() {
        BusinessClock clock = at("2026-12-08T10:00:00.987654Z", "UTC");

        assertThat(clock.nowTime()).isEqualTo(LocalTime.of(10, 0, 0));
    }

    @Test
    void fileStampIsDateDashHourMinute() {
        assertThat(at("2026-12-09T09:02:59Z", "Asia/Kolkata").fileStamp()).isEqualTo("20261209-1432");
    }
}
