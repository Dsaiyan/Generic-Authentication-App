package org.auth.auth_backend.services.Implementations;

import lombok.RequiredArgsConstructor;
import org.auth.auth_backend.repositories.TokenRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class TokenCleanupService {
    private final TokenRepository tokenRepository;
    private final Logger logger = LoggerFactory.getLogger(TokenCleanupService.class);

    // Runs at 1:00 AM every day
    @Scheduled(cron = "0 0 1 * * ?")
    @Transactional
    public void cleanUpOldTokens() {
        logger.info("Starting scheduled cleanup of expired/revoked tokens...");

        // Option A: Delete everything expired or revoked immediately
        tokenRepository.deleteExpiredOrRevokedTokens(Instant.now());

        // Option B: Keep for 7 days then delete (better for debugging/audit)
        // Instant threshold = Instant.now().minus(7, ChronoUnit.DAYS);
        // tokenRepository.deleteTokensOlderThan(threshold);

        logger.info("Cleanup completed successfully.");
    }
}
