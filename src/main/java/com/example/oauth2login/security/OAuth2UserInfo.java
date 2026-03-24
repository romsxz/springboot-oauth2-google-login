package com.example.oauth2login.security;

import java.util.Map;

/**
 * Abstract base class for extracting user info from different OAuth2 providers.
 * Extend this for GitHub, Facebook, etc.
 */
public abstract class OAuth2UserInfo {

    protected final Map<String, Object> attributes;

    protected OAuth2UserInfo(Map<String, Object> attributes) {
        this.attributes = attributes;
    }

    public Map<String, Object> getAttributes() {
        return attributes;
    }

    public abstract String getId();
    public abstract String getName();
    public abstract String getEmail();
    public abstract String getImageUrl();
}
