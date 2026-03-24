package com.example.oauth2login.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * OpenAPI / Swagger UI configuration.
 *
 * How to test protected endpoints with Swagger UI:
 * 1. Visit http://localhost:8080/swagger-ui.html
 * 2. Navigate to: http://localhost:8080/oauth2/authorization/google (new tab)
 * 3. Complete Google login -> you are redirected to /auth-success.html with ?token=...
 * 4. Copy the JWT token from the success page
 * 5. Back in Swagger UI, click "Authorize" (top right)
 * 6. Paste the token in the "bearerAuth" field and click Authorize
 * 7. All protected endpoints will now include the Authorization header
 */
@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        final String bearerSchemeName = "bearerAuth";

        return new OpenAPI()
                .info(buildApiInfo())
                .servers(List.of(
                        new Server().url("http://localhost:8080").description("Local Development")
                ))
                .addSecurityItem(new SecurityRequirement().addList(bearerSchemeName))
                .components(new Components()
                        .addSecuritySchemes(bearerSchemeName,
                                new SecurityScheme()
                                        .name(bearerSchemeName)
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description(
                                                "Paste your JWT token here. " +
                                                "Get a token by visiting: " +
                                                "http://localhost:8080/oauth2/authorization/google"
                                        )
                        )
                );
    }

    private Info buildApiInfo() {
        return new Info()
                .title("Spring Boot OAuth2 Google Login API")
                .version("1.0.0")
                .description("""
                        ## Overview
                        RESTful API demonstrating OAuth2 Google Login with JWT authentication.

                        ## Authentication Flow
                        1. **Login**: Visit `/oauth2/authorization/google` to start the Google OAuth2 flow
                        2. **Callback**: After Google login, you are redirected to `/auth-success.html?token=<JWT>`
                        3. **API Access**: Use the JWT as a Bearer token in the `Authorization` header

                        ## Quick Start with Swagger UI
                        1. Open the link: [Login with Google](http://localhost:8080/oauth2/authorization/google)
                        2. Copy the token from the success page
                        3. Click **Authorize** above and paste the token
                        4. Test the protected endpoints below
                        """)
                .contact(new Contact()
                        .name("Spring Boot OAuth2 Demo")
                        .url("https://github.com"))
                .license(new License()
                        .name("MIT License")
                        .url("https://opensource.org/licenses/MIT"));
    }
}
