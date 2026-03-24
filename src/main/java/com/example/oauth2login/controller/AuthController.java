package com.example.oauth2login.controller;

import com.example.oauth2login.dto.ApiResponse;
import com.example.oauth2login.dto.TokenValidationResponse;
import com.example.oauth2login.security.JwtTokenProvider;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Authentication endpoints.
 *
 * The actual OAuth2 authorization (/oauth2/authorization/google) is handled
 * by Spring Security automatically — no controller needed for that.
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "OAuth2 login initiation and token management")
public class AuthController {

    private final JwtTokenProvider jwtTokenProvider;

    @Value("${app.jwt.expiration-ms:86400000}")
    private long jwtExpirationMs;

    @GetMapping("/login-url")
    @Operation(
        summary = "Get Google OAuth2 Login URL",
        description = """
            Returns the URL to initiate Google OAuth2 login.
            
            **Flow:**
            1. Copy the `loginUrl` from the response
            2. Open it in your browser
            3. Complete Google authentication
            4. You will be redirected to `/auth-success.html?token=<JWT>`
            5. Copy the JWT and use it in the Authorize button above
            """
    )
    @SecurityRequirements // No auth required for this endpoint
    @io.swagger.v3.oas.annotations.responses.ApiResponse(
        responseCode = "200",
        description = "Login URL returned successfully"
    )
    public ResponseEntity<ApiResponse<Map<String, String>>> getLoginUrl(
            @RequestHeader(value = "X-Forwarded-Proto", required = false, defaultValue = "http") String proto,
            @RequestHeader(value = "Host", required = false, defaultValue = "localhost:8080") String host) {

        String loginUrl = proto + "://" + host + "/oauth2/authorization/google";
        return ResponseEntity.ok(ApiResponse.success("Google OAuth2 login URL", Map.of(
                "loginUrl", loginUrl,
                "provider", "Google",
                "description", "Open this URL in your browser to authenticate with Google"
        )));
    }

    @PostMapping("/token/validate")
    @Operation(
        summary = "Validate a JWT Token",
        description = "Validates the given JWT token and returns its claims if valid."
    )
    @SecurityRequirements
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Token is valid"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Token is invalid or expired")
    })
    public ResponseEntity<ApiResponse<TokenValidationResponse>> validateToken(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                content = @Content(examples = @ExampleObject(
                    value = "{\"token\": \"eyJhbGciOiJIUzI1NiJ9...\"}"
                ))
            )
            @RequestBody Map<String, String> request) {

        String token = request.get("token");
        if (token == null || token.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Token is required"));
        }

        if (!jwtTokenProvider.validateToken(token)) {
            return ResponseEntity.ok().body(ApiResponse.success(
                    TokenValidationResponse.builder()
                            .valid(false)
                            .message("Token is invalid or expired")
                            .build()));
        }

        Long userId = jwtTokenProvider.getUserIdFromToken(token);
        String email = jwtTokenProvider.getEmailFromToken(token);
        java.util.Date expiresAt = jwtTokenProvider.getExpirationFromToken(token);

        return ResponseEntity.ok(ApiResponse.success(
                "Token is valid",
                TokenValidationResponse.builder()
                        .valid(true)
                        .userId(userId)
                        .email(email)
                        .expiresAt(expiresAt)
                        .message("Token is valid")
                        .build()));
    }

    @GetMapping("/status")
    @Operation(
        summary = "Check Authentication Status",
        description = "Returns the current authentication status. Requires a valid JWT Bearer token."
    )
    @Parameter(name = "Authorization", description = "Bearer JWT token", required = true)
    public ResponseEntity<ApiResponse<Map<String, Object>>> getAuthStatus() {
        return ResponseEntity.ok(ApiResponse.success(
                "Authenticated",
                Map.of("authenticated", true, "message", "Your JWT token is valid and active")
        ));
    }
}
