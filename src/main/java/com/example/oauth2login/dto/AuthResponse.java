package com.example.oauth2login.dto;

import lombok.Builder;
import lombok.Getter;

/**
 * Response payload returned after successful authentication containing the JWT.
 */
@Getter
@Builder
public class AuthResponse {

    private final String tokenType;
    private final String accessToken;
    private final long expiresIn;

    public static AuthResponse of(String accessToken, long expiresInMs) {
        return AuthResponse.builder()
                .tokenType("Bearer")
                .accessToken(accessToken)
                .expiresIn(expiresInMs / 1000) // convert to seconds
                .build();
    }
}
