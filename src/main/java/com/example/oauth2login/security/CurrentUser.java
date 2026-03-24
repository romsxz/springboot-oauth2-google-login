package com.example.oauth2login.security;

import org.springframework.security.core.annotation.AuthenticationPrincipal;

import java.lang.annotation.*;

/**
 * Custom annotation that injects the currently authenticated UserPrincipal
 * into controller method parameters. Wraps @AuthenticationPrincipal.
 *
 * Usage: public ResponseEntity<?> getMe(@CurrentUser UserPrincipal user)
 */
@Target({ElementType.PARAMETER, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@AuthenticationPrincipal
public @interface CurrentUser {
}
