package com.indentia.backend.common.time;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

import org.springframework.stereotype.Component;

import com.indentia.backend.config.IndentProperties;

/**
 * "Now" as the business sees it (DEC-021): the date, time and file stamp in the configured time zone
 * ({@code app.indent.timezone}, default {@code Asia/Kolkata}), never in the JVM's zone.
 *
 * <p>This is the only place that converts the UTC {@link Clock} into business time.
 */
@Component
public class BusinessClock {

    private static final DateTimeFormatter FILE_STAMP = DateTimeFormatter.ofPattern("yyyyMMdd-HHmm");

    private final Clock clock;
    private final ZoneId zone;

    public BusinessClock(Clock clock, IndentProperties properties) {
        this.clock = clock;
        this.zone = properties.zoneId();
    }

    /** The current instant in the business time zone. */
    public ZonedDateTime now() {
        return ZonedDateTime.now(clock.withZone(zone));
    }

    /** Today's business date. It decides the date and the daily counter of a new indent. */
    public LocalDate today() {
        return now().toLocalDate();
    }

    /** The current business time, to the second (the {@code indent_time} column). */
    public LocalTime nowTime() {
        return now().toLocalTime().truncatedTo(ChronoUnit.SECONDS);
    }

    /** Stamp for generated file names, {@code yyyyMMdd-HHmm}, e.g. {@code 20261209-1432}. */
    public String fileStamp() {
        return FILE_STAMP.format(now());
    }
}
