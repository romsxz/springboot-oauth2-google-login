package com.example.oauth2login.security;

import com.example.oauth2login.exception.OAuth2AuthenticationProcessingException;

import java.util.Map;

/**
 * Factory that returns the correct OAuth2UserInfo implementation
 * based on the provider registration ID. Add new providers here.
 */
public class OAuth2UserInfoFactory {

    private OAuth2UserInfoFactory() {}

    public static OAuth2UserInfo getOAuth2UserInfo(String registrationId,
                                                    Map<String, Object> attributes) {
        if ("google".equalsIgnoreCase(registrationId)) {
            return new GoogleOAuth2UserInfo(attributes);
        }
        throw new OAuth2AuthenticationProcessingException(
                "Login with " + registrationId + " is not supported yet.");
    }
}
