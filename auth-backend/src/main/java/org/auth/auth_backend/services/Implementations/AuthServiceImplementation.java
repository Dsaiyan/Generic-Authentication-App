package org.auth.auth_backend.services.Implementations;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.Base64;
import java.util.UUID;

import javax.management.relation.RoleNotFoundException;

import org.auth.auth_backend.dtos.LoginRequestDTO;
import org.auth.auth_backend.dtos.TokenResponseDTO;
import org.auth.auth_backend.dtos.UserRequestDTO;
import org.auth.auth_backend.dtos.UserResponseDTO;
import org.auth.auth_backend.mapper.TokenMapper;
import org.auth.auth_backend.mapper.UserMapper;
import org.auth.auth_backend.models.RefreshToken;
import org.auth.auth_backend.models.User;
import org.auth.auth_backend.repositories.TokenRepository;
import org.auth.auth_backend.repositories.UserRepository;
import org.auth.auth_backend.security.CookieService;
import org.auth.auth_backend.security.JwtService;
import org.auth.auth_backend.services.AuthService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthServiceImplementation implements AuthService {
    private final UserServiceImplementation userService;
    private final UserRepository userRepository ;
    private final JwtService jwtService ;
    private final AuthenticationManager authenticationManager;
    private final TokenMapper tokenMapper ;
    private final UserMapper userMapper ;
    private final Logger logger = LoggerFactory.getLogger(AuthServiceImplementation.class);
    private final TokenRepository tokenRepository;
    private final CookieService cookieService ;

    //=================================================================================================
    //========================= Login, Authentication and Token Generation ============================
    //=================================================================================================
    @Override
    @Transactional
    public TokenResponseDTO login(LoginRequestDTO loginRequestDTO) {
        // authenticate request
        Authentication authentication = authenticate(loginRequestDTO) ;
        logger.info("Authentication info : {}", authentication);

        // get user details
        User user = userRepository.findByEmail(loginRequestDTO.email())
                .orElseThrow(()-> new BadCredentialsException("Invalid Credentials")) ;
        if( !user.isEnabled()){
            throw new DisabledException("User is not available anymore") ;
        }

        // Revoke all previous tokens for this specific user
        revokeAllUserTokens(user); 
        // This uses your existing repository method: tokenRepository.revokeAllByPlainUser(user)

        // if all correct then generate jwt token
        // generate refreshToken and
        // save it into RefreshToken table with jti, user details and token itself
        String jti = UUID.randomUUID().toString() ;
        String refreshToken = jwtService.generateOpaqueRefreshToken();
        // save the refresh token to the database for later validation and blacklisting if needed
        buildAndSaveRefreshTokenObject(user, jti, refreshToken) ;

        // add the refresh token to the cookie in the response
        cookieService.attachRefreshTokenCookie(refreshToken);

        // then generate access token
        String accessToken = jwtService.generateAccessToken(user) ;

        // return generated access token with this refresh token
        return tokenMapper.toTokenResponseDTO(accessToken,userMapper.toResponseDTO(user));
    }

    private Authentication authenticate(LoginRequestDTO requestDTO){
        try{
            return authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(requestDTO.email(),requestDTO.password()));
        }catch (AuthenticationException authenticationException){
            throw new BadCredentialsException("Invalid Credentials");
        }
    }

    //==================================================================================================
    //================================ Registration and Logout =========================================
    //==================================================================================================

    @Override
    @Transactional
    public UserResponseDTO register(UserRequestDTO userRequestDTO) throws RoleNotFoundException {
        return userService.createUser(userRequestDTO);
    }

    @Override
    @Transactional
    public void logout(String refreshToken) {
        String hashedToken = hashToken(refreshToken);
        Instant now = Instant.now();

        // 1. Find the token to identify the user
        tokenRepository.findByHashedToken(hashedToken).ifPresent(token -> {
            User user = token.getUser();
            
            // 2. WIPE EVERYTHING for this user
            // This ensures no other session can be used even if this cookie is cleared
            tokenRepository.revokeAllForUser(user, now);
            
            logger.info("Global logout successful for user: {}", user.getEmail());
        });

        // 3. Clear the cookie and prevent caching
        cookieService.clearRefreshTokenCookie();
        cookieService.addNoStoreHeader();
    }
    
    //=================================================================================================
    //================================ Refresh Token Handling =========================================
    //=================================================================================================

    // This method will create a RefreshToken object and save it to the database
    public void buildAndSaveRefreshTokenObject(User user, String jti, String token){
        // create a RefreshToken object and save it to the database
        // we will save the hashed version of the token for security reasons
        // get current time and calculate expiration time from the token
        Instant now = Instant.now();

        RefreshToken refreshToken = RefreshToken.builder()
                .jti(jti)
                .user(user)
                .hashedToken(hashToken(token)) // Hash here!
                .createdAt(now)
                .expiresAt(now.plusSeconds(jwtService.getRefreshTtlSeconds()))
                .isRevoked(false)
                .build();
        tokenRepository.save(refreshToken);
    }


    //=================================================================================================
    //==================== Issue New Access Token And Rotation Logic ==================================
    //=================================================================================================

    // this method will issue a new accessToken and a new refresh token
    @Override
    @Transactional
    public TokenResponseDTO issueNewAccessToken(String rawToken) {
        // 1. Hash the incoming raw token to find it in the DB
        String hashedIncoming = hashToken(rawToken);
        RefreshToken stored = tokenRepository.findByHashedToken(hashedIncoming)
                .orElseThrow(() -> new BadCredentialsException("Invalid Refresh Token"));

        // 2. Detection of Replay Attack (Reuse)
        // also Graceful handling of concurrent requests
        if (stored.isRevoked()) {
            Instant graceLimit = stored.getRevokedAt().plusSeconds(30); // 30s window

            if (Instant.now().isAfter(graceLimit)) {
                revokeAllUserTokens(stored.getUser());
                throw new BadCredentialsException("Breach detected: Refresh token reused");
            }
            // Valid race condition: return the latest active session data
            return findNewestTokenInFamily(stored.getReplacedByToken(), stored.getUser());
        }
        
        // 3. Expiration Validation
        if (stored.getExpiresAt().isBefore(Instant.now())) {
            throw new BadCredentialsException("Refresh Token Expired");
        }
        // Capture time once for the entire transaction block
        Instant now = Instant.now();

        // Extra step to kill all the previous refresh token 
        // Kill all OTHER families/sessions
        // This keeps the current 'stored' token alive for one more second so we can rotate it
        tokenRepository.revokeAllOthersForUser(stored.getUser(), stored.getJti(), now);

        // 4. Atomic Rotation
        User user = stored.getUser();
        String newJti = UUID.randomUUID().toString();
        String newRawToken = jwtService.generateOpaqueRefreshToken(); // NEW Opaque Token

        // Mark old token as revoked
        stored.setRevoked(true);
        stored.setRevokedAt(now);
        stored.setReplacedByToken(newJti);
        tokenRepository.save(stored);

        // 5. Save the new Opaque token
        buildAndSaveRefreshTokenObject(user, newJti, newRawToken);

        // 6. Generate new Jwt Access Token
        String accessToken = jwtService.generateAccessToken(user);

        // 7. Add the new refresh token to the cookie in the response
        cookieService.attachRefreshTokenCookie(newRawToken);

        return tokenMapper.toTokenResponseDTO(accessToken, userMapper.toResponseDTO(user));
    }

    //=================================================================================================
    //========================== Security Enhancements and Breach Detection ===========================
    //=================================================================================================

    // This method will revoke all tokens for a user (e.g., on detected breach)
    public void revokeAllUserTokens(User user) {
        // clear all refresh tokens for the user in the cookie as well
        cookieService.clearRefreshTokenCookie();
        // Revoke all tokens for the user (e.g., on detected breach)
        tokenRepository.revokeAllForUser(user, Instant.now());
    }

    // Method for hashing tokens before saving to the database
    public String hashToken(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(token.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Error hashing token", e);
        }
    }

    // This method will find the newest token in the same family
    // (same jti) to return in case of concurrent requests
    private TokenResponseDTO findNewestTokenInFamily(String childJti, User user) {
        // 1. Fetch the child token that was issued when the current one was revoked
        RefreshToken childToken = tokenRepository.findByJti(childJti)
                .orElseThrow(() -> new BadCredentialsException("Token family broken"));

        // 2. If the child is also revoked, it means even newer tokens exist.
        // Follow the chain to the latest "live" one.
        while (childToken.isRevoked() && childToken.getReplacedByToken() != null) {
            childToken = tokenRepository.findByJti(childToken.getReplacedByToken())
                    .orElseThrow(() -> new BadCredentialsException("Token family broken"));
        }

        // 3. We've reached the current active refresh token.
        // Note: We cannot send back the "raw" token because it's already hashed in DB.
        // In a grace period, we typically return the NEWEST access token
        // but the client must use the last raw refresh token it successfully received.
        String newAccessToken = jwtService.generateAccessToken(user);

        // Safety: If the latest token is expired, the user must log in again.
        if (childToken.getExpiresAt().isBefore(Instant.now())) {
            throw new BadCredentialsException("Token family expired");
        }

        return tokenMapper.toTokenResponseDTO(
                newAccessToken,
                userMapper.toResponseDTO(user)
        );
        // Pro-Tip: For the findNewestTokenInFamily to be ultra-secure,
        // in Future also check if the IP address of the grace-period request
        // matches the IP of the original request that performed the rotation
    }
}