package com.org.knox.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI/Swagger configuration.
 * - Defines API metadata visible in Swagger UI
 * - Declares a global Bearer JWT security scheme
 */
@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Knox Integration API",
                version = "v1",
                description = "API for integrations with external services and a simple JWT-based login.\n\nSwagger authentication:\n1) Click the Authorize button (top-right).\n2) Paste the raw JWT (do NOT include 'Bearer ').\n3) Click Authorize. The token will be sent to all secured endpoints automatically.\n4) Public endpoints like /api/auth/login work without a token."
        ),
        servers = {
                @Server(url = "http://localhost:8080", description = "Local Dev")
        },
        security = {
                @SecurityRequirement(name = "bearer-jwt")
        }
)
@SecurityScheme(
        name = "bearer-jwt",
        type = SecuritySchemeType.HTTP,
        bearerFormat = "JWT",
        scheme = "bearer",
        description = "Provide the JWT token returned from /api/auth/login"
)
public class OpenApiConfig {
}
