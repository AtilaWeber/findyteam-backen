package com.findyteam.config;

import jakarta.ws.rs.core.Application;

import org.eclipse.microprofile.openapi.annotations.OpenAPIDefinition;
import org.eclipse.microprofile.openapi.annotations.enums.SecuritySchemeType;
import org.eclipse.microprofile.openapi.annotations.info.Info;
import org.eclipse.microprofile.openapi.annotations.security.SecurityScheme;

/**
 * OpenAPI: registra o esquema Bearer JWT (botão "Authorize" no Swagger UI).
 *
 * Importante: NÃO aplicamos security global aqui, porque /api/usuarios e /api/usuarios/login
 * são públicos. A exigência de token fica explícita nas Resources protegidas via
 * @SecurityRequirement(name = "jwt").
 */
@OpenAPIDefinition(
    info = @Info(title = "FindyTeam API", version = "1.0.0")
)
@SecurityScheme(
    securitySchemeName = "jwt",
    type = SecuritySchemeType.HTTP,
    scheme = "bearer",
    bearerFormat = "JWT"
)
public class OpenApiConfig extends Application {
}
