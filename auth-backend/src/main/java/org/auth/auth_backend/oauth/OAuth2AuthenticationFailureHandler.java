package org.auth.auth_backend.oauth;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Handles OAuth2 authentication failures
 * <p>
 * Returns JSON error responses instead of redirects, consistent with API behavior
 * Logs detailed error information for debugging
 * </p>
 */
@Component
@RequiredArgsConstructor
public class OAuth2AuthenticationFailureHandler implements AuthenticationFailureHandler {

    private static final Logger logger = LoggerFactory.getLogger(OAuth2AuthenticationFailureHandler.class);
    private final ObjectMapper objectMapper;
    @Value("${app.frontend.url.failure-url}")
    private String FRONTEND_FAILURE_URL;

    @Override
    public void onAuthenticationFailure(
            @NonNull HttpServletRequest request,
            HttpServletResponse response,
            @NonNull AuthenticationException exception) throws IOException{

        logger.error("OAuth2 Authentication failed: {}", exception.getMessage(), exception);

        // Set response status and content type
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);

        // Create error response
        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("success", false);
        errorResponse.put("message", "OAuth2 authentication failed");
        errorResponse.put("error", exception.getMessage());
        errorResponse.put("timestamp", System.currentTimeMillis());

        // Log detailed information based on exception type
        if (exception.getCause() != null) {
            logger.error("OAuth2 failure root cause: {}", exception.getCause().getMessage());
            errorResponse.put("details", exception.getCause().getMessage());
        }

        // Write JSON response
        response.getWriter().write(objectMapper.writeValueAsString(errorResponse));
        response.sendRedirect(FRONTEND_FAILURE_URL);
        response.getWriter().flush();
    }
}

