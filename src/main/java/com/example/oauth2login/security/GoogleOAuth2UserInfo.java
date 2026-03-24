package com.example.oauth2login.security;

import java.util.Map;

/**
 * Extracts user profile data from Google's OAuth2 userinfo response.
 * Google's userinfo endpoint returns: sub, name, given_name, family_name,
 * picture, email, email_verified, locale.
 */
public class GoogleOAuth2UserInfo extends OAuth2UserInfo {

    public GoogleOAuth2UserInfo(Map<String, Object> attributes) {
        super(attributes);
    }

    @Override
    public String getId() {
        return (String) attributes.get("sub");
    }

    @Override
    public String getName() {
        return (String) attributes.get("name");
    }

    @Override
    public String getEmail() {
        return (String) attributes.get("email");
    }

    @Override
    public String getImageUrl() {
        return (String) attributes.get("picture");
    }
}
