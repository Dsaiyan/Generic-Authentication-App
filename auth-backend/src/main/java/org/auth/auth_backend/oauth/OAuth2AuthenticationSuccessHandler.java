package org.auth.auth_backend.oauth;


import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.UUID;

import org.auth.auth_backend.dtos.TokenResponseDTO;
import org.auth.auth_backend.mapper.TokenMapper;
import org.auth.auth_backend.mapper.UserMapper;
import org.auth.auth_backend.models.RefreshToken;
import org.auth.auth_backend.models.User;
import org.auth.auth_backend.repositories.TokenRepository;
import org.auth.auth_backend.security.CookieService;
import org.auth.auth_backend.security.JwtService;
import org.auth.auth_backend.services.Implementations.AuthServiceImplementation;
import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

/**
 * Handles successful OAuth2 authentication
 * <p>
 * Flow:
 * 1. Extract OAuth2User from authentication
 * 2. Get provider ID (registration ID) from OAuth2AuthenticationToken
 * 3. Use factory to get appropriate provider handler
 * 4. Validate OAuth2 attributes
 * 5. Extract user info and create/get user from database
 * 6. Issue JWT access token and opaque refresh token
 * 7. Return TokenResponseDTO as JSON response (not redirect)
 */
@Component
@RequiredArgsConstructor
public class OAuth2AuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    private static final Logger logger =
            LoggerFactory.getLogger(OAuth2AuthenticationSuccessHandler.class);

    private final JwtService jwtService;
    private final CookieService cookieService;
    private final OAuth2ProviderHandlerFactory providerHandlerFactory;
    private final OAuth2UserService oAuth2UserService;
    private final AuthServiceImplementation authServiceImplementation ;
    private final TokenMapper tokenMapper;
    private final UserMapper userMapper;
    private final TokenRepository tokenRepository;
    @Value("${app.frontend.url.success-url}")
    private String FRONTEND_SUCCESS_URL ;
    @Value("${app.frontend.url.failure-url}")
    private String FRONTEND_FAILURE_URL ;

    @Override
    public void onAuthenticationSuccess(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull Authentication authentication) throws IOException{

        logger.info("OAuth2 Authentication successful");

        try {
            // Step 1: Extract OAuth2User from authentication
            OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();

            // Step 2: Get provider ID (registration ID) from OAuth2AuthenticationToken
            // stores the registrationId (e.g., "google", "github")
            // Note: authentication.getName() returns the user's name/ID, not the provider!
            if (!(authentication instanceof OAuth2AuthenticationToken oAuth2Token)) {
                logger.error("Authentication is not OAuth2AuthenticationToken");
                sendErrorResponse(response, "Invalid authentication type",
                                 HttpServletResponse.SC_BAD_REQUEST);
                return;
            }

            String registrationId = oAuth2Token.getAuthorizedClientRegistrationId();
            logger.info("OAuth2 registration ID (provider): {}", registrationId);

            // Step 3: Get provider handler from factory
            OAuth2ProviderHandler providerHandler = providerHandlerFactory.getHandler(registrationId);

            if (providerHandler == null) {
                logger.error("No OAuth2 provider handler found for registration ID: {}", registrationId);
                sendErrorResponse(response, "Unsupported OAuth2 provider",
                                 HttpServletResponse.SC_BAD_REQUEST);
                return;
            }

            // Step 4: Validate OAuth2 attributes
            if (!providerHandler.validateRequiredAttributes(oAuth2User)) {
                logger.error("OAuth2User missing required attributes for provider: {}", registrationId);
                sendErrorResponse(response, "Missing required OAuth2 attributes",
                                 HttpServletResponse.SC_BAD_REQUEST);
                return;
            }

            // Step 5: Extract user info and create/get user
            OAuth2UserInfo oAuth2UserInfo = providerHandler.extractUserInfo(oAuth2User);

            if (!oAuth2UserInfo.isValid()) {
                logger.error("Invalid OAuth2UserInfo: {}", oAuth2UserInfo);
                sendErrorResponse(response, "Invalid user information from OAuth2 provider",
                                 HttpServletResponse.SC_BAD_REQUEST);
                return;
            }

            User user = oAuth2UserService.createOrGetOAuth2User(oAuth2UserInfo);
            logger.info("User processed for OAuth2 login: userId={}, email={}, provider={}",
                       user.getId(), user.getEmail(), user.getProvider());

            // Step 6: I got a saved new or updated user, now I can issue tokens for this user
            // Multi-Device Session Strategy:
            // - If user already has a refresh token in THIS browser's cookie, rotate it (revoke old, issue new)
            // - If no token in cookie, it's a fresh login from this device -> issue new token
            // - Tokens from OTHER devices remain active and functional
            // This allows seamless access across desktop, laptop, tablet, etc.

            String existingRefreshToken = cookieService.getRefreshTokenFromCookies();

            if (existingRefreshToken != null) {
                Optional<RefreshToken> refreshTokenEntity = tokenRepository.findByHashedToken(
                        authServiceImplementation.hashToken(existingRefreshToken));

                if (refreshTokenEntity.isPresent() &&
                        refreshTokenEntity.get().getUser().getId().equals(user.getId())) {
                    // Same user, same browser -> rotate the token (revoke old, issue new)
                    logger.info("Token rotation for existing session - User: {}", user.getId());
                    TokenResponseDTO tokenResponseDTO =
                            authServiceImplementation.issueNewAccessToken(existingRefreshToken);

                    sendSuccessResponse(response, tokenResponseDTO);
                }
                else {
                    // Different user in cookie or token doesn't exist -> issue fresh token
                    logger.warn("Fresh OAuth2 login for user: {} (ignoring unrelated cookie)", user.getId());
                    issueNewTokenResponse(user, response);
                }
            }
            else{
                // No token in cookie -> fresh login from this device
                logger.info("Fresh OAuth2 login from new device - User: {}", user.getId());
                issueNewTokenResponse(user, response);
            }

            // Multi-Device Support Note:
            // Previously there was an issue where tokens from multiple devices would accumulate.
            // This is actually DESIRED behavior for multi-device support:
            // - Desktop user logs in -> Token A created (Desktop session active)
            // - Same user logs in on Laptop -> Token B created (Laptop session active)
            // - Both Token A and Token B remain active (isRevoked = false)
            // - User can use EITHER token to refresh their access token
            // - When user logs out from one device, ONLY that token is revoked
            // - Other devices remain logged in (true multi-device log out strategy)
            // This allows users to seamlessly use multiple devices without being logged out from
            // one when they log in from another. Each device has its own refresh token, and they can be managed independently.

        } catch (Exception e) {
            logger.error("Unexpected error during OAuth2 authentication success handling", e);
            sendErrorResponse(response, "An error occurred during authentication",
                            HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
    /**
     * Issue new Token Response and sent it
     */
    private void issueNewTokenResponse(User user, HttpServletResponse response) throws IOException {
        // Step 1: Issue JWT access token
        String accessToken = jwtService.generateAccessToken(user);
        logger.debug("Generated access token for user: {}", user.getId());

        // Step 2: Generate opaque refresh token
        String jti = UUID.randomUUID().toString();
        String refreshToken = jwtService.generateOpaqueRefreshToken();

        // Step 3: Save refresh token to database
        authServiceImplementation.buildAndSaveRefreshTokenObject(user,jti, refreshToken);

        // Step 4: Attach refresh token to cookie
        cookieService.attachRefreshTokenCookie(refreshToken);
        logger.info("Attached refresh token to cookie");

        // Step 5: Build response DTO
        TokenResponseDTO tokenResponse = tokenMapper.toTokenResponseDTO(
                accessToken,
                userMapper.toResponseDTO(user)
        );
        // Step 6: Send JSON response (not redirect)
        sendSuccessResponse(response, tokenResponse);
    }

    /**
     * Sends JSON success response
     */
    private void sendSuccessResponse(HttpServletResponse response, TokenResponseDTO tokenResponse)
            throws IOException {
        // response.setStatus(HttpServletResponse.SC_OK);
        // response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        // response.getWriter().write(objectMapper.writeValueAsString(tokenResponse));
        // response.getWriter().flush();
        // logger.info("Sent OAuth2 success response with tokens");

        response.sendRedirect(FRONTEND_SUCCESS_URL);
        logger.info("OAuth2 success redirect sent to frontend");
    }

    /**
     * Sends JSON error response
     */
    private void sendErrorResponse(HttpServletResponse response, String message, int statusCode)
            throws IOException {
        // response.setStatus(statusCode);
        // response.setContentType(MediaType.APPLICATION_JSON_VALUE);

        // var errorMap = new java.util.HashMap<String, Object>();
        // errorMap.put("success", false);
        // errorMap.put("message", message);
        // errorMap.put("timestamp", System.currentTimeMillis());

        // response.getWriter().write(objectMapper.writeValueAsString(errorMap));
        // response.getWriter().flush();

        String redirectUrl = FRONTEND_FAILURE_URL + 
        "?error=" + URLEncoder.encode(message, StandardCharsets.UTF_8);

        response.sendRedirect(redirectUrl);
    }
}
