package org.auth.auth_backend.repositories;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import org.auth.auth_backend.models.RefreshToken;
import org.auth.auth_backend.models.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface TokenRepository extends JpaRepository<RefreshToken, UUID> {
   Optional<RefreshToken> findByJti(String jti);

   Optional<RefreshToken> findByHashedToken(String hashedToken);

   @Modifying
   @Transactional
   @Query("UPDATE RefreshToken t SET t.isRevoked = true, t.revokedAt = :now " +
          "WHERE t.user = :user AND t.isRevoked = false")
   void revokeAllForUser(@Param("user") User user, @Param("now") Instant now);

   @Transactional
   @Modifying
   @Query("UPDATE RefreshToken t SET t.isRevoked = true, t.revokedAt = :now " +
          "WHERE t.user = :user AND t.isRevoked = false AND t.jti <> :currentJti")
   void revokeAllOthersForUser(@Param("user") User user, @Param("currentJti") String currentJti, @Param("now") Instant now);

   @Modifying
   @Transactional
   @Query("DELETE FROM RefreshToken r WHERE r.expiresAt < :now OR r.isRevoked = true")
   void deleteExpiredOrRevokedTokens(Instant now);

   // Optional: Keep revoked tokens for a few days for audit before deleting
   //   @Modifying
   //   @Transactional
   //   @Query("DELETE FROM RefreshToken r WHERE r.expiresAt < :threshold")
   //   void deleteTokensOlderThan(Instant threshold);

   //   @Modifying
   //   @Transactional
   //   @Query("UPDATE RefreshToken r SET r.isRevoked = true WHERE r.jti = :jti")
   //   void revokeByJai(String jti);
}
