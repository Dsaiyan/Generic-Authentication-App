package org.auth.auth_backend.oauth;

import org.auth.auth_backend.models.Provider;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Google-specific OAuth2 provider handler
 * Extracts user information from Google's OAuth2 response: email, name, picture, etc.
 * <p>
 * Google provides these standard OIDC claims:
 * - sub: Subject (unique Google user ID)
 * - email: User's email address
 * - email_verified: Whether email is verified
 * - given_name: First name
 * - family_name: Last name
 * - picture: Profile picture URL
 * - locale: Language/locale preference
 */
@Component
public class GoogleOAuth2ProviderHandler implements OAuth2ProviderHandler {

    private static final Logger logger = LoggerFactory.getLogger(GoogleOAuth2ProviderHandler.class);

    private static final String PROVIDER_ID = "google";

    // Google's standard OIDC claim names
    private static final String SUB = "sub";                   // Unique Google user ID
    private static final String EMAIL = "email";               // User's email
    private static final String GIVEN_NAME = "given_name";     // First name
    private static final String FAMILY_NAME = "family_name";   // Last name
    private static final String PICTURE = "picture";           // Profile picture URL
    //private static final String LOCALE = "locale";             // User's locale
    //private static final String EMAIL_VERIFIED = "email_verified";

    @Override
    public OAuth2UserInfo extractUserInfo(OAuth2User oAuth2User) {
        logger.info("Extracting user info from Google OAuth2User");

        // Get attributes map from OAuth2User
        var attributes = oAuth2User.getAttributes();

        // Extract fields - Google provides these as standard OIDC claims
        String email = (String) attributes.get(EMAIL);
        String firstName = (String) attributes.get(GIVEN_NAME);
        String lastName = (String) attributes.get(FAMILY_NAME);
        String picture = (String) attributes.get(PICTURE);
        String providerId = (String) attributes.get(SUB);

        // For OAuth2 providers, we typically don't have gender from Google
        // Set it to null or default value, can be updated later by user
        String gender = "Other"; // Default

        logger.debug("Extracted Google user: email={}, firstName={}, lastName={}",
                    email, firstName, lastName);

        return OAuth2UserInfo.builder()
                .email(email)
                .firstName(firstName)
                .lastName(lastName)
                .picture(picture)
                .gender(gender)
                .provider(Provider.GOOGLE)
                .providerId(providerId)
                .build();
    }

    @Override
    public String getProviderId() {
        return PROVIDER_ID;
    }

    @Override
    public boolean validateRequiredAttributes(OAuth2User oAuth2User) {
        var attributes = oAuth2User.getAttributes();

        // Email and sub (provider ID) are required
        String email = (String) attributes.get(EMAIL);
        String sub = (String) attributes.get(SUB);

        boolean isValid = email != null && !email.isBlank()
                       && sub != null && !sub.isBlank();

        if (!isValid) {
            logger.warn("Google OAuth2User missing required attributes: email={}, sub={}",
                       email != null, sub != null);
        }

        return isValid;
    }
}

