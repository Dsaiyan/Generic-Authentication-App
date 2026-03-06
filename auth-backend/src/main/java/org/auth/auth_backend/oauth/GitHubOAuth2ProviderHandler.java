package org.auth.auth_backend.oauth;

import org.auth.auth_backend.models.Provider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Component;

@Component
public class GitHubOAuth2ProviderHandler implements OAuth2ProviderHandler{

    private final Logger logger = LoggerFactory.getLogger(GitHubOAuth2ProviderHandler.class);
    private static final String PROVIDER_ID = "github";

    // GitHub's standard OIDC claim names
    private static final String SUB = "id";                   // Unique Google user ID
    private static final String EMAIL = "html_url";               // User's email
    private static final String FIRST_NAME = "login";     // First name
    //private static final String LAST_NAME = "family_name";   // Last name
    private static final String PICTURE = "avatar_url";           // Profile picture URL

    @Override
    public OAuth2UserInfo extractUserInfo(OAuth2User oAuth2User) {
        logger.info("Extracting user info from GitHub OAuth2User");

        // get the attributes map from OAuth2User
        var attributes = oAuth2User.getAttributes();

        // GitHub provides these fields in its OAuth2 response
        String email = (String) attributes.get(EMAIL); // GitHub may not provide email
        String name = (String) attributes.get(FIRST_NAME); // Full name
        String picture = (String) attributes.get(PICTURE); // Profile picture URL
        String providerId = String.valueOf(attributes.get(SUB)); // GitHub's unique user ID

        // Set it to null or default value, can be updated later by user
        String gender = "Other"; // Default

        logger.debug("Extracted GitHub user: email={}, name={}, picture={}, providerId={}",
                email, name, picture,providerId);


        return OAuth2UserInfo.builder()
                .email(email)
                .firstName(name) // GitHub provides full name in "name" field, we can store it in firstName or split it if needed
                .lastName("NoLastName") // GitHub does not provide separate first/last name fields,
                .gender(gender)
                .picture(picture)
                .provider(Provider.GITHUB)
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
        String sub = attributes.get(SUB).toString();

        boolean isValid = email != null &&
                !email.isBlank() &&
                sub != null &&
                !sub.isBlank();

        if( !isValid){
            logger.warn("GitHub OAuth2User missing required attributes: email={}, sub={}",
                    email != null, sub != null);
        }
        return isValid;
    }
}
