package com.example.oauth2login.security;

import com.example.oauth2login.entity.AuthProvider;
import com.example.oauth2login.entity.Role;
import com.example.oauth2login.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
@DisplayName("JwtTokenProvider Tests")
class JwtTokenProviderTest {

    private JwtTokenProvider jwtTokenProvider;

    private static final String TEST_SECRET =
            "myVeryLongAndSecureSecretKeyForJWTSigningWithOAuth2GoogleLogin2024";
    private static final long EXPIRATION_MS = 86400000L; // 24h

    @BeforeEach
    void setUp() {
        jwtTokenProvider = new JwtTokenProvider();
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtSecret", TEST_SECRET);
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtExpirationMs", EXPIRATION_MS);
    }

    private Authentication buildAuthentication(Long userId) {
        User user = User.builder()
                .id(userId)
                .name("Test User")
                .email("test@gmail.com")
                .provider(AuthProvider.GOOGLE)
                .role(Role.USER)
                .emailVerified(true)
                .build();

        UserPrincipal principal = UserPrincipal.create(user);
        return new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());
    }

    @Test
    @DisplayName("Should generate a valid JWT token")
    void shouldGenerateValidToken() {
        Authentication auth = buildAuthentication(1L);

        String token = jwtTokenProvider.generateToken(auth);

        assertThat(token).isNotNull().isNotBlank();
        assertThat(token.split("\\.")).hasSize(3); // header.payload.signature
    }

    @Test
    @DisplayName("Should validate a valid JWT token as true")
    void shouldValidateValidToken() {
        Authentication auth = buildAuthentication(1L);
        String token = jwtTokenProvider.generateToken(auth);

        boolean isValid = jwtTokenProvider.validateToken(token);

        assertThat(isValid).isTrue();
    }

    @Test
    @DisplayName("Should return false for invalid token")
    void shouldRejectInvalidToken() {
        boolean isValid = jwtTokenProvider.validateToken("not.a.valid.jwt");

        assertThat(isValid).isFalse();
    }

    @Test
    @DisplayName("Should return false for empty token")
    void shouldRejectEmptyToken() {
        assertThat(jwtTokenProvider.validateToken("")).isFalse();
        assertThat(jwtTokenProvider.validateToken(null)).isFalse();
    }

    @Test
    @DisplayName("Should return false for tampered token")
    void shouldRejectTamperedToken() {
        Authentication auth = buildAuthentication(1L);
        String token = jwtTokenProvider.generateToken(auth);
        String tampered = token + "tampered";

        assertThat(jwtTokenProvider.validateToken(tampered)).isFalse();
    }

    @Test
    @DisplayName("Should extract correct user ID from token")
    void shouldExtractUserIdFromToken() {
        Long userId = 42L;
        Authentication auth = buildAuthentication(userId);
        String token = jwtTokenProvider.generateToken(auth);

        Long extractedId = jwtTokenProvider.getUserIdFromToken(token);

        assertThat(extractedId).isEqualTo(userId);
    }

    @Test
    @DisplayName("Should extract correct email from token")
    void shouldExtractEmailFromToken() {
        Authentication auth = buildAuthentication(1L);
        String token = jwtTokenProvider.generateToken(auth);

        String email = jwtTokenProvider.getEmailFromToken(token);

        assertThat(email).isEqualTo("test@gmail.com");
    }

    @Test
    @DisplayName("Should return non-null expiration date")
    void shouldReturnExpiration() {
        Authentication auth = buildAuthentication(1L);
        String token = jwtTokenProvider.generateToken(auth);

        java.util.Date expiry = jwtTokenProvider.getExpirationFromToken(token);

        assertThat(expiry).isNotNull();
        assertThat(expiry).isAfter(new java.util.Date());
    }

    @Test
    @DisplayName("Should generate token from user ID directly")
    void shouldGenerateTokenFromUserId() {
        String token = jwtTokenProvider.generateTokenFromUserId(99L);

        assertThat(token).isNotNull();
        assertThat(jwtTokenProvider.validateToken(token)).isTrue();
        assertThat(jwtTokenProvider.getUserIdFromToken(token)).isEqualTo(99L);
    }
}
