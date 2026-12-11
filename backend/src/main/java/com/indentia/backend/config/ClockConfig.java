package com.indentia.backend.config;

import java.time.Clock;

import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * The application's source of time. Code asks an injected {@link Clock} (or the
 * {@code BusinessClock} built on it) instead of calling {@code now()}, so tests can fix the time.
 * The clock itself is UTC; the business time zone is applied by {@code BusinessClock}.
 */
@Configuration(proxyBeanMethods = false)
class ClockConfig {

    @Bean
    @ConditionalOnMissingBean
    Clock clock() {
        return Clock.systemUTC();
    }
}
