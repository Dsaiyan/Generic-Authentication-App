package org.auth.auth_backend.oauth;

import org.auth.auth_backend.models.Provider;
import lombok.Builder;
import lombok.Getter;

/**
 * Standardized DTO for OAuth2 user information extracted from different providers
 * This allows us to treat user data from Google, GitHub, Facebook uniformly
 */
@Getter
@Builder
public class OAuth2UserInfo {

    private String email;           // Unique identifier
    private String firstName;       // Given name
    private String lastName;        // Family name
    private String picture;         // Profile picture URL (optional)
    private String gender;          // User gender if available (optional)
    private Provider provider;      // Which OAuth2 provider (GOOGLE, GITHUB, FACEBOOK)
    private String providerId;      // Provider's unique user ID (e.g., Google's "sub" claim)

    /**
     * Validates that essential OAuth2 user data is present
     * @return true if email and provider are not null
     */
    public boolean isValid() {
        return this.email != null && !this.email.isBlank()
               && this.provider != null;
    }
}

