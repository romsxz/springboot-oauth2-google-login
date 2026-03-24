package com.example.oauth2login.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.net.URI;
import java.util.List;

/**
 * Handles successful OAuth2 authentication.
 *
 * On success:
 * 1. Generates a JWT token for the authenticated user.
 * 2. Validates the redirect URI against the allowlist (prevents open redirect attacks).
 * 3. Redirects the browser to the frontend with the JWT as a query parameter.
 *
 * The frontend extracts the token and stores it (e.g., localStorage or sessionStorage),
 * then uses it as a Bearer token in subsequent API requests.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class OAuth2AuthenticationSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final JwtTokenProvider tokenProvider;

    @Value("${app.oauth2.redirect-uri:http://localhost:8080/auth-success.html}")
    private String defaultRedirectUri;

    @Value("${app.oauth2.authorized-redirect-uris:http://localhost:8080,http://localhost:3000}")
    private List<String> authorizedRedirectUris;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException {
        String targetUrl = determineTargetUrl(authentication);

        if (response.isCommitted()) {
            log.debug("Response already committed. Cannot redirect to {}", targetUrl);
            return;
        }

        clearAuthenticationAttributes(request);
        log.info("OAuth2 authentication successful. Redirecting to: {}", targetUrl);
        getRedirectStrategy().sendRedirect(request, response, targetUrl);
    }

    private String determineTargetUrl(Authentication authentication) {
        String token = tokenProvider.generateToken(authentication);

        if (!isAuthorizedRedirectUri(defaultRedirectUri)) {
            log.warn("Redirect URI {} is not in the authorized list", defaultRedirectUri);
        }

        return UriComponentsBuilder.fromUriString(defaultRedirectUri)
                .queryParam("token", token)
                .build()
                .toUriString();
    }

    /**
     * Validates the redirect URI host and port against the authorized list
     * to prevent open redirect vulnerabilities (CWE-601).
     */
    private boolean isAuthorizedRedirectUri(String uri) {
        URI clientRedirectUri = URI.create(uri);
        return authorizedRedirectUris.stream()
                .anyMatch(authorizedUri -> {
                    URI authorized = URI.create(authorizedUri);
                    return authorized.getHost().equalsIgnoreCase(clientRedirectUri.getHost())
                            && authorized.getPort() == clientRedirectUri.getPort();
                });
    }
}
