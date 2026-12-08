package com.indentia.backend.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Demo data seeding ({@code app.seed.*}). Keep disabled outside local/demo environments.
 *
 * @param enabled whether demo users are created on startup
 */
@ConfigurationProperties(prefix = "app.seed")
public record SeedProperties(boolean enabled) {
}
