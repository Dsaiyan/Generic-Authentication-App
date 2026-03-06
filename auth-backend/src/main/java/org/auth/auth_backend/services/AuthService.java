package org.auth.auth_backend.services;

import javax.management.relation.RoleNotFoundException;

import org.auth.auth_backend.dtos.LoginRequestDTO;
import org.auth.auth_backend.dtos.TokenResponseDTO;
import org.auth.auth_backend.dtos.UserRequestDTO;
import org.auth.auth_backend.dtos.UserResponseDTO;
import org.auth.auth_backend.exceptions.UserNotFoundException;

public interface AuthService {
    // Returns a list containing authentication token and user details
    TokenResponseDTO login(LoginRequestDTO loginRequestDTO) throws UserNotFoundException;

    // Returns a list containing registration confirmation and user details
    UserResponseDTO register(UserRequestDTO userRequestDTO) throws RoleNotFoundException;

    // Invalidate the given authentication token
    void logout(String token);

    TokenResponseDTO issueNewAccessToken(String refreshToken);
}
