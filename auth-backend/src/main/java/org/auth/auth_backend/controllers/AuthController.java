package org.auth.auth_backend.controllers;

import javax.management.relation.RoleNotFoundException;

import org.auth.auth_backend.dtos.LoginRequestDTO;
import org.auth.auth_backend.dtos.TokenResponseDTO;
import org.auth.auth_backend.dtos.UserRequestDTO;
import org.auth.auth_backend.dtos.UserResponseDTO;
import org.auth.auth_backend.security.CookieService;
import org.auth.auth_backend.services.Implementations.AuthServiceImplementation;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthServiceImplementation authService;
    private final CookieService cookieService;

    // Login endpoint
    @PostMapping("/login")
    public ResponseEntity<TokenResponseDTO> userLogin(
            @Valid @RequestBody LoginRequestDTO requestDTO){

        return ResponseEntity.ok(authService.login(requestDTO));
    }
    
    // Register endpoint
    @PostMapping("/register")
    public ResponseEntity<UserResponseDTO> userRegister(
        @Valid @RequestBody UserRequestDTO requestDTO) throws RoleNotFoundException {

        return ResponseEntity.ok(authService.register(requestDTO));
    }

    // Logout endpoint
    @PostMapping("/logout")
    public ResponseEntity<Void> userLogout() {
        // Extract directly from cookie via service
        String token = cookieService.getRefreshTokenFromCookies();
        if (token == null || token.isEmpty()) {
            throw new BadCredentialsException("Refresh token cookie is missing");
        }
        authService.logout(token);
        return ResponseEntity.ok().build();
    }

    // Refresh token endpoint
    @PostMapping("/refresh")
    public ResponseEntity<TokenResponseDTO> refreshToken() {
        // Extract directly from cookie via service
        String rawToken = cookieService.getRefreshTokenFromCookies();

        if (rawToken == null || rawToken.isEmpty()) {
            throw new BadCredentialsException("Refresh token cookie is missing");
        }
        return ResponseEntity.ok(authService.issueNewAccessToken(rawToken));
    }
}
