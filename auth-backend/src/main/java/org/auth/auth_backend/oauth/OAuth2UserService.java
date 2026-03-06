package org.auth.auth_backend.oauth;

import java.util.Optional;
import java.util.Set;

import org.auth.auth_backend.models.Role;
import org.auth.auth_backend.models.User;
import org.auth.auth_backend.repositories.RoleRepository;
import org.auth.auth_backend.repositories.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

/**
 * Service for handling OAuth2 user creation and lookup
 * <p>
 * This service:
 * 1. Checks if user already exists by email
 * 2. If exists: returns the user (optionally verify provider matches)
 * 3. If new: creates user with OAuth2 provider info
 * <p>
 * Important notes:
 * - We use email as the unique identifier for users, since OAuth2 providers typically provide email
 * No password is set for OAuth2 users (they authenticate via OAuth2 provider)
 */
@Service
@RequiredArgsConstructor
public class OAuth2UserService {

    private static final Logger logger =
            LoggerFactory.getLogger(OAuth2UserService.class);

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    /**
     * Creates or gets an OAuth2 user
     *
     * @param oAuth2UserInfo Standardized user info extracted from OAuth2 provider
     * @return User entity (created or existing)
     */
    @Transactional
    public User createOrGetOAuth2User(OAuth2UserInfo oAuth2UserInfo) {
        logger.info("Processing OAuth2 user login: email={}, provider={}",
                   oAuth2UserInfo.getEmail(), oAuth2UserInfo.getProvider());

        // Step 1: Check if user exists by email
        Optional<User> existingUser = userRepository.findByEmail(oAuth2UserInfo.getEmail());

        if (existingUser.isPresent()) {
            User user = existingUser.get();
            logger.info("User already exists with email: {}, provider: {}",
                       user.getEmail(), user.getProvider());

            // Optional: Verify provider matches
            // This prevents account hijacking if someone registers with email locally
            // then tries to log in with OAuth2 using same email from different provider
            if (!user.getProvider().equals(oAuth2UserInfo.getProvider())) {
                logger.warn("User email exists with different provider. Email: {}, Expected: {}, Found: {}",
                           user.getEmail(), oAuth2UserInfo.getProvider(), user.getProvider());

                // For now, we allow this (user can have multiple providers on same email)
                // If you want strict isolation, throw exception here:
                // throw new OAuthEmailMismatchException("Email already registered with " + user.getProvider());
                // Or Update to new provider if needed (optional)
                user.setProvider(oAuth2UserInfo.getProvider());
                user.setProviderId(oAuth2UserInfo.getProviderId());
                userRepository.save(user);
            }
            return user;
        }

        // Step 2: User doesn't exist, create new user
        logger.info("Creating new OAuth2 user: email={}, provider={}",
                   oAuth2UserInfo.getEmail(), oAuth2UserInfo.getProvider());

        return createNewOAuth2User(oAuth2UserInfo);
    }

    /**
     * Creates a new user from OAuth2 information
     *
     * @param oAuth2UserInfo Standardized user info
     * @return Newly created User entity
     */
    private User createNewOAuth2User(OAuth2UserInfo oAuth2UserInfo) {
        // get Default Role from Role Repository
        Optional<Role> role = roleRepository.findByName("ROLE_USER") ;
        // Create user entity from OAuth2 info
        User user = User.builder()
                .email(oAuth2UserInfo.getEmail())
                .firstName(oAuth2UserInfo.getFirstName() != null ? oAuth2UserInfo.getFirstName() : "")
                .lastName(oAuth2UserInfo.getLastName() != null ? oAuth2UserInfo.getLastName() : "")
                .gender(oAuth2UserInfo.getGender() != null ? oAuth2UserInfo.getGender() : "Other")
                .profilePictureUrl(oAuth2UserInfo.getPicture())
                .provider(oAuth2UserInfo.getProvider())
                .providerId(oAuth2UserInfo.getProviderId())
                .roles(Set.of( role.get()))  // No roles by default
                .build();

        // OAuth2 users don't need a password (they authenticate via OAuth2 provider)

        User savedUser = userRepository.save(user);
        logger.info("Successfully created new OAuth2 user: email={}, userId={}",
                   savedUser.getEmail(), savedUser.getId());

        return savedUser;
    }
}

