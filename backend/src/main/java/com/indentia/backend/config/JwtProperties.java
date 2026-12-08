package com.indentia.backend.config;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * JWT settings ({@code app.jwt.*}).
 *
 * @param secret        base64-encoded HMAC secret, at least 32 bytes once decoded
 * @param expiryMinutes access-token lifetime in minutes
 * @param issuer        value of the {@code iss} claim
 */
@Validated
@ConfigurationProperties(prefix = "app.jwt")
public record JwtProperties(
        @NotBlank(message = "app.jwt.secret (JWT_SECRET) must be set")
        String secret,

        @Min(1) long expiryMinutes,
        @NotBlank String issuer) {}
