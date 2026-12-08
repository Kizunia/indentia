package com.indentia.backend.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;

/**
 * OpenAPI metadata for Swagger UI. Every operation requires a Bearer JWT unless it is
 * annotated with an empty {@code @SecurityRequirements}, as the login endpoint is.
 */
@Configuration(proxyBeanMethods = false)
class OpenApiConfig {

    static final String BEARER_SCHEME = "bearerAuth";

    @Bean
    OpenAPI indentiaOpenApi(@Value("${app.api.version:0.0.1}") String version) {
        return new OpenAPI()
                .info(new Info()
                        .title("Indentia API")
                        .version(version)
                        .description("Organize Indent System backend. Obtain a token from POST /api/auth/login, "
                                + "then click Authorize and paste it."))
                .components(new Components()
                        .addSecuritySchemes(
                                BEARER_SCHEME,
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList(BEARER_SCHEME));
    }
}
