package org.auth.auth_backend.oauth;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Factory for discovering and managing OAuth2 provider handlers
 * <p>
 * This class automatically discovers all @Component implementations of
 * OAuth2ProviderHandler and registers them by their provider ID.
 * This allows for easy addition of new providers (GitHub, Facebook, etc.)
 * without modifying this class - just create a new handler component.
 * <p>
 * Example: To add GitHub support:
 * 1. Create GitHubOAuth2ProviderHandler extends OAuth2ProviderHandler
 * 2. Mark it with @Component
 * 3. Update application.properties with GitHub OAuth2 config
 * Done! Factory will auto-discover it.
 */

@Component
@RequiredArgsConstructor
public class OAuth2ProviderHandlerFactory {

    private static final Logger logger =
            LoggerFactory.getLogger(OAuth2ProviderHandlerFactory.class);

    private final ApplicationContext applicationContext;
    private Map<String, OAuth2ProviderHandler> handlers;

    /**
     * Initializes the factory by discovering all OAuth2ProviderHandler implementations
     * This is called automatically after bean construction via @PostConstruct
     */
    @PostConstruct
    public void init() {
        handlers = new HashMap<>();

        // Get all beans that implement OAuth2ProviderHandler
        var handlerBeans = applicationContext.getBeansOfType(OAuth2ProviderHandler.class);

        logger.info("Discovered {} OAuth2 provider handlers", handlerBeans.size());

        handlerBeans.forEach((name, handler) -> {
            String providerId = handler.getProviderId();
            handlers.put(providerId, handler);
            logger.info("Registered OAuth2 provider handler: {} -> {}", providerId, name);
        });
    }

    /**
     * Gets the handler for a specific OAuth2 provider
     *
     * @param registrationId The OAuth2 registration ID
     *                       (e.g., "google", "GitHub", "facebook")
     * @return The handler for this provider, or null if not found
     */
    public OAuth2ProviderHandler getHandler(String registrationId) {
        if (handlers == null) {
            init();
        }

        OAuth2ProviderHandler handler = handlers.get(registrationId);

        if (handler == null) {
            logger.warn("No OAuth2 provider handler found for registration ID: {}", registrationId);
        }

        return handler;
    }

    /**
     * Checks if a provider is supported
     *
     * @param registrationId The OAuth2 registration ID
     * @return true if handler exists for this provider
     */
    public boolean isProviderSupported(String registrationId) {
        if (handlers == null) {
            init();
        }
        return handlers.containsKey(registrationId);
    }

    /**
     * Gets all registered provider IDs
     *
     * @return Set of provider IDs
     */
    public Set<String> getSupportedProviders() {
        if (handlers == null) {
            init();
        }
        return handlers.keySet();
    }
}

