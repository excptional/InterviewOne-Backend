package com.example.InterviewOne.oauth2;

import lombok.Getter;

import java.util.Map;

public class OAuth2UserInfo {

    private final Map<String, Object> attributes;
    @Getter
    private final String provider;

    public OAuth2UserInfo(Map<String, Object> attributes, String provider) {
        this.attributes = attributes;
        this.provider = provider;
    }

    public String getEmail() {
        return (String) attributes.get("email");
    }

    public String getName() {
        // Google uses "name", LinkedIn OpenID also uses "name"
        return (String) attributes.get("name");
    }

    public String getProviderId() {
        // Google uses "sub", LinkedIn OpenID uses "sub"
        return (String) attributes.get("sub");
    }

}