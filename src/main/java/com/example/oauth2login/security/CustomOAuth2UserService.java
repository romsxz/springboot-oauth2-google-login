package com.example.oauth2login.security;

import com.example.oauth2login.entity.AuthProvider;
import com.example.oauth2login.entity.Role;
import com.example.oauth2login.entity.User;
import com.example.oauth2login.exception.OAuth2AuthenticationProcessingException;
import com.example.oauth2login.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.InternalAuthenticationServiceException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * Custom OIDC user service that intercepts Google's login flow.
 *
 * Why OidcUserService instead of DefaultOAuth2UserService?
 * Because the config includes the "openid" scope, which causes Google to return
 * an OIDC ID token. Spring Security then uses OidcUserService (not DefaultOAuth2UserService).
 * Using the wrong base service causes a ClassCastException at runtime.
 *
 * Flow:
 * 1. Delegate to Spring's OidcUserService to fetch and validate the OIDC token.
 * 2. Extract user info (email, name, picture) from the OIDC attributes.
 * 3. Create or update the user in our database.
 * 4. Return our UserPrincipal (which implements OidcUser) so it flows correctly
 *    through the rest of the Spring Security pipeline and our JWT handler.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class CustomOAuth2UserService implements OAuth2UserService<OidcUserRequest, OidcUser> {

    private final UserRepository userRepository;

    // Spring's built-in OIDC user service — handles token validation and userinfo fetch
    private final OidcUserService delegate = new OidcUserService();

    @Override
    public OidcUser loadUser(OidcUserRequest userRequest) throws OAuth2AuthenticationException {
        OidcUser oidcUser = delegate.loadUser(userRequest);

        try {
            return processOidcUser(userRequest, oidcUser);
        } catch (AuthenticationException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new InternalAuthenticationServiceException(ex.getMessage(), ex);
        }
    }

    private OidcUser processOidcUser(OidcUserRequest userRequest, OidcUser oidcUser) {
        String registrationId = userRequest.getClientRegistration().getRegistrationId();

        OAuth2UserInfo userInfo = OAuth2UserInfoFactory.getOAuth2UserInfo(
                registrationId, oidcUser.getAttributes());

        if (!StringUtils.hasText(userInfo.getEmail())) {
            throw new OAuth2AuthenticationProcessingException(
                    "Email not found from OAuth2 provider. " +
                    "Ensure your Google account has a verified email address.");
        }

        return userRepository.findByEmail(userInfo.getEmail())
                .map(existingUser -> updateExistingUser(existingUser, registrationId, userInfo))
                .map(user -> UserPrincipal.create(user, oidcUser))
                .orElseGet(() -> {
                    User newUser = registerNewUser(registrationId, userInfo);
                    log.info("Registered new user: {} via {}", newUser.getEmail(), registrationId);
                    return UserPrincipal.create(newUser, oidcUser);
                });
    }

    private User registerNewUser(String registrationId, OAuth2UserInfo userInfo) {
        User user = User.builder()
                .name(userInfo.getName())
                .email(userInfo.getEmail())
                .imageUrl(userInfo.getImageUrl())
                .emailVerified(true)
                .provider(AuthProvider.valueOf(registrationId.toUpperCase()))
                .providerId(userInfo.getId())
                .role(Role.USER)
                .build();

        log.info("Registering new user: {} via {}", userInfo.getEmail(), registrationId);
        return userRepository.save(user);
    }

    private User updateExistingUser(User existingUser, String registrationId, OAuth2UserInfo userInfo) {
        AuthProvider provider = AuthProvider.valueOf(registrationId.toUpperCase());

        if (!existingUser.getProvider().equals(provider)) {
            throw new OAuth2AuthenticationProcessingException(
                    "You are already registered with " + existingUser.getProvider() + ". " +
                    "Please use your " + existingUser.getProvider() + " account to login.");
        }

        existingUser.setName(userInfo.getName());
        existingUser.setImageUrl(userInfo.getImageUrl());
        log.debug("Updated existing user: {}", existingUser.getEmail());
        return userRepository.save(existingUser);
    }
}
