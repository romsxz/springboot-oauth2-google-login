package com.example.oauth2login.dto;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * Public-facing user data transfer object.
 * Never expose sensitive fields (e.g., providerId, internal IDs beyond what's needed).
 */
@Getter
@Builder
public class UserDto {

    private Long id;
    private String name;
    private String email;
    private String imageUrl;
    private String provider;
    private String role;
    private Boolean emailVerified;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
