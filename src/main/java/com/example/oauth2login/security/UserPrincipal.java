package com.example.oauth2login.security;

import com.example.oauth2login.entity.User;
import lombok.Getter;
import lombok.Setter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;
import org.springframework.security.oauth2.core.oidc.OidcUserInfo;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Unified principal that works for both:
 * - OIDC flow (Google with openid scope) → implements OidcUser
 * - JWT filter flow → implements UserDetails
 *
 * OidcUser extends OAuth2User, so this covers all cases.
 */
@Getter
@Setter
public class UserPrincipal implements OidcUser, UserDetails {

    private final Long id;
    private final String email;
    private final String name;
    private final String imageUrl;
    private final Collection<? extends GrantedAuthority> authorities;

    // OAuth2 / OIDC attributes from Google
    private Map<String, Object> attributes;

    // OIDC-specific (populated during OAuth2 login with openid scope)
    private OidcIdToken idToken;
    private OidcUserInfo userInfo;

    private UserPrincipal(Long id, String email, String name, String imageUrl,
                          Collection<? extends GrantedAuthority> authorities) {
        this.id = id;
        this.email = email;
        this.name = name;
        this.imageUrl = imageUrl;
        this.authorities = authorities;
    }

    public static UserPrincipal create(User user) {
        List<GrantedAuthority> authorities = List.of(
                new SimpleGrantedAuthority("ROLE_" + user.getRole().name())
        );
        return new UserPrincipal(
                user.getId(),
                user.getEmail(),
                user.getName(),
                user.getImageUrl(),
                authorities
        );
    }

    /**
     * Used during plain OAuth2 login (no openid scope).
     */
    public static UserPrincipal create(User user, Map<String, Object> attributes) {
        UserPrincipal principal = UserPrincipal.create(user);
        principal.setAttributes(attributes);
        return principal;
    }

    /**
     * Used during OIDC login (openid scope — Google's default).
     * Stores the ID token and user info for full OIDC compliance.
     */
    public static UserPrincipal create(User user, OidcUser oidcUser) {
        UserPrincipal principal = UserPrincipal.create(user);
        principal.setAttributes(oidcUser.getAttributes());
        principal.setIdToken(oidcUser.getIdToken());
        principal.setUserInfo(oidcUser.getUserInfo());
        return principal;
    }

    // ---- OidcUser (OIDC-specific) ----

    @Override
    public Map<String, Object> getClaims() {
        return attributes != null ? attributes : Collections.emptyMap();
    }

    @Override
    public OidcUserInfo getUserInfo() {
        return userInfo;
    }

    @Override
    public OidcIdToken getIdToken() {
        return idToken;
    }

    // ---- OAuth2User ----

    @Override
    public Map<String, Object> getAttributes() {
        return attributes;
    }

    // ---- UserDetails ----

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public String getPassword() {
        return null; // OAuth2/OIDC only — no local password
    }

    @Override
    public boolean isAccountNonExpired() { return true; }

    @Override
    public boolean isAccountNonLocked() { return true; }

    @Override
    public boolean isCredentialsNonExpired() { return true; }

    @Override
    public boolean isEnabled() { return true; }
}
