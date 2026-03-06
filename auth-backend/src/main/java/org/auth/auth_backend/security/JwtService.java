package org.auth.auth_backend.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.Getter;
import org.auth.auth_backend.models.Role;
import org.auth.auth_backend.models.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.*;

// This service will handle all JWT related operations such as:
// 1. Generating  JWT tokens,
// 2. Validating JWT tokens,
// 3. Extracting information from JWT tokens
//        Like-> get username, expiration date, roles, etc.
// 4. Refreshing JWT tokens -> Creating new tokens when the old ones expire,
//        provided the refresh token is valid.
// 5. Blacklisting tokens -> Invalidate tokens on logout or other security events.
// 6. Configuring token expiration times and signing algorithms.
// 7. Integrating with user details service to load user-specific data during token validation.
// 8. Handling token storage if necessary (e.g., for refresh tokens).
// Below methods are not necessarily implemented yet.
// 9. Providing utility methods for encoding and decoding JWTs.
// 10. Ensuring compliance with security best practices for JWT handling.
// Implement these functionalities as needed for our application progress

//Steps to implement JWT service:
// 1. Add dependencies for JWT library (e.g., jjwt or java-jwt)
// 2. Create methods for generating and validating tokens
// 3. Use secret keys for signing tokens securely
// 4. Integrate with Spring Security for authentication and authorization

@Service
public class JwtService {
    private final SecretKey key;
    private final long accessTtlSeconds;
    @Getter
    private final long refreshTtlSeconds;
    private final String issuer;

    public JwtService(@Value("${security.jwt.secret}") String secret,
                      @Value("${security.jwt.access-ttl-seconds}") long accessTtlSeconds,
                      @Value("${security.jwt.refresh-ttl-seconds}") long refreshTtlSeconds,
                      @Value("${security.jwt.issuer}")String issuer) {
        // Generate a secret key from the provided string
        if( secret == null || secret.length() < 64) {
            throw new IllegalArgumentException(
                    "Secret key must be at least 64 characters long for HS256 algorithm");
        }
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.accessTtlSeconds = accessTtlSeconds;
        this.refreshTtlSeconds = refreshTtlSeconds;
        this.issuer = issuer;
    }

    // Method to generate access token
    public String generateAccessToken(User user){
        Instant now = Instant.now();
        List<?> roles = user.getRoles() == null ? List.of() :
                user.getRoles().stream().map(Role::getName).toList();

        Map<String, ?> claims = Map.of(
                "roles", roles,
                "email", user.getEmail(),
                "typ", "access"
        );

        return Jwts.builder()
                .id(UUID.randomUUID().toString())
                .subject(user.getId().toString())
                .issuer(issuer)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(accessTtlSeconds)))
                .claims(claims)
                .signWith(key, Jwts.SIG.HS512 )
                .compact();
    }

    // Method to generate refresh token
    //    public String generateRefreshToken(User user, String jti){
    //        Instant now = Instant.now() ;
    //
    //        return  Jwts.builder()
    //                .id(jti)
    //                .subject(user.getId().toString())
    //                .issuer(issuer)
    //                .issuedAt(Date.from(now))
    //                .expiration(Date.from(now.plusSeconds(refreshTtlSeconds)))
    //                .claim("typ","refresh")
    //                .signWith(key, Jwts.SIG.HS512)
    //                .compact();
    //    }

    // updated refresh token generation method converted from jwt to opaque token
    public String generateOpaqueRefreshToken() {
        // Generate a random opaque token (e.g., UUID)
        byte[] randomBytes = new byte[32]; // 256 bits of entropy
        new SecureRandom().nextBytes(randomBytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
    }

    // parse jwt token
    public Jws<Claims> parse(String token){
        try {
            return Jwts.parser()
                    .verifyWith(key)
                    .build().parseSignedClaims(token);
        }catch (JwtException e) {
            throw new JwtException(e.getMessage());
        }
    }

    // checking if Access token
    public boolean isAccessToken(String token){
        Claims claims = parse(token).getPayload();
        return "access".equals(claims.get("typ"));
    }

    // checking if refresh token

    // get token id


}
