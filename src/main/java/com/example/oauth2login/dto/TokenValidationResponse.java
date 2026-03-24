package com.example.oauth2login.dto;

import lombok.Builder;
import lombok.Getter;

import java.util.Date;

/**
 * Response for the token validation endpoint.
 */
@Getter
@Builder
public class TokenValidationResponse {

    private final boolean valid;
    private final Long userId;
    private final String email;
    private final Date expiresAt;
    private final String message;
}
