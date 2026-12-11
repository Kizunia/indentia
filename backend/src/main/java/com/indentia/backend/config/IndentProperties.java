package com.indentia.backend.config;

import java.time.DateTimeException;
import java.time.ZoneId;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

/**
 * Indent business settings ({@code app.indent.*}, docs/plan/contracts/configuration.md).
 *
 * <p>{@code application.yml} is the authoritative place for the defaults and for the environment variables
 * that feed them; the {@link DefaultValue} annotations only keep the record usable without it.
 *
 * @param timezone            time zone of the business date and time. PROVISIONAL (DEC-021); an unknown id
 *                            stops the application at startup
 * @param allowDuplicateItems whether the same item may appear twice in one indent. PROVISIONAL (DEC-009)
 * @param indentNumberPrefix  prefix of an indent number, e.g. {@code IND-}. PROVISIONAL (DEC-010)
 * @param itemSearchLimit     most rows an item lookup returns
 * @param exportBatchSize     rows read per batch when exporting to Excel
 */
@Validated
@ConfigurationProperties(prefix = "app.indent")
public record IndentProperties(
        @DefaultValue("Asia/Kolkata") String timezone,
        @DefaultValue("false") boolean allowDuplicateItems,

        @DefaultValue("IND-") @NotBlank @Size(max = 10) @Pattern(regexp = "[A-Za-z0-9-]*")
        String indentNumberPrefix,

        @DefaultValue("20") @Min(1) @Max(100) int itemSearchLimit,
        @DefaultValue("500") @Min(1) int exportBatchSize) {

    public IndentProperties {
        try {
            ZoneId.of(timezone);
        } catch (DateTimeException | NullPointerException ex) {
            throw new IllegalArgumentException(
                    "app.indent.timezone (APP_TIMEZONE) is '" + timezone
                            + "', which is not a valid time zone id. Use an IANA id such as Asia/Kolkata.",
                    ex);
        }
    }

    /** The configured business time zone. */
    public ZoneId zoneId() {
        return ZoneId.of(timezone);
    }
}
