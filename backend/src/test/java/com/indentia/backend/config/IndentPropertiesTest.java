package com.indentia.backend.config;

import java.time.ZoneId;

import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Configuration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Binding and startup validation of {@code app.indent.*}, without a database. */
class IndentPropertiesTest {

    @Configuration
    @EnableConfigurationProperties(IndentProperties.class)
    static class Config {}

    private final ApplicationContextRunner runner = new ApplicationContextRunner().withUserConfiguration(Config.class);

    @Test
    void defaultsAreTheContractsDefaults() {
        runner.run(context -> {
            IndentProperties properties = context.getBean(IndentProperties.class);
            assertThat(properties.zoneId()).isEqualTo(ZoneId.of("Asia/Kolkata"));
            assertThat(properties.allowDuplicateItems()).isFalse();
            assertThat(properties.indentNumberPrefix()).isEqualTo("IND-");
            assertThat(properties.itemSearchLimit()).isEqualTo(20);
            assertThat(properties.exportBatchSize()).isEqualTo(500);
        });
    }

    @Test
    void bindsConfiguredValues() {
        runner.withPropertyValues(
                        "app.indent.timezone=UTC",
                        "app.indent.allow-duplicate-items=true",
                        "app.indent.indent-number-prefix=REQ-",
                        "app.indent.item-search-limit=5",
                        "app.indent.export-batch-size=100")
                .run(context -> {
                    IndentProperties properties = context.getBean(IndentProperties.class);
                    assertThat(properties.zoneId()).isEqualTo(ZoneId.of("UTC"));
                    assertThat(properties.allowDuplicateItems()).isTrue();
                    assertThat(properties.indentNumberPrefix()).isEqualTo("REQ-");
                    assertThat(properties.itemSearchLimit()).isEqualTo(5);
                    assertThat(properties.exportBatchSize()).isEqualTo(100);
                });
    }

    @Test
    void anUnknownTimeZoneStopsStartupWithAClearMessage() {
        runner.withPropertyValues("app.indent.timezone=Mars/Olympus_Mons").run(context -> {
            assertThat(context).hasFailed();
            assertThat(rootMessages(context.getStartupFailure()))
                    .contains("app.indent.timezone")
                    .contains("APP_TIMEZONE")
                    .contains("Mars/Olympus_Mons");
        });
    }

    @Test
    void aBadPrefixOrLimitStopsStartup() {
        runner.withPropertyValues("app.indent.indent-number-prefix=has space")
                .run(context -> assertThat(context).hasFailed());
        runner.withPropertyValues("app.indent.indent-number-prefix=")
                .run(context -> assertThat(context).hasFailed());
        runner.withPropertyValues("app.indent.item-search-limit=0")
                .run(context -> assertThat(context).hasFailed());
        runner.withPropertyValues("app.indent.export-batch-size=0")
                .run(context -> assertThat(context).hasFailed());
    }

    @Test
    void theRecordRejectsABadZoneDirectly() {
        assertThatThrownBy(() -> new IndentProperties("Nowhere/Land", false, "IND-", 20, 500))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("not a valid time zone id");
    }

    private static String rootMessages(Throwable failure) {
        StringBuilder all = new StringBuilder();
        for (Throwable t = failure; t != null; t = t.getCause()) {
            all.append(t.getMessage()).append(" | ");
        }
        return all.toString();
    }
}
