package org.auth.auth_backend.oauth;

import org.springframework.security.oauth2.core.user.OAuth2User;

/**
 * Strategy interface for handling different OAuth2 providers
 * Each provider (Google, GitHub, Facebook) implements this to extract user info
 * in their specific format and convert it to standardized OAuth2UserInfo
 */
public interface OAuth2ProviderHandler {

    /**
     * Extracts standardized user information from provider-specific OAuth2User
     *
     * @param oAuth2User The OAuth2User returned by the provider
     * @return OAuth2UserInfo object with standardized fields
     */
    OAuth2UserInfo extractUserInfo(OAuth2User oAuth2User);

    /**
     * Gets the provider name/type (e.g., "google", "GitHub", "facebook")
     * This should match the registration ID in application.properties
     *
     * @return provider name
     */
    String getProviderId();

    /**
     * Validates that the OAuth2User has all required attributes for this provider
     *
     * @param oAuth2User The OAuth2User to validate
     * @return true if user has all required attributes, false otherwise
     */
    boolean validateRequiredAttributes(OAuth2User oAuth2User);
}

