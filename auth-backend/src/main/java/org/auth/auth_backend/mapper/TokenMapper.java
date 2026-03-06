package org.auth.auth_backend.mapper;

import org.auth.auth_backend.dtos.TokenResponseDTO;
import org.auth.auth_backend.dtos.UserResponseDTO;
import org.springframework.stereotype.Component;

@Component
public class TokenMapper {

    public TokenResponseDTO toTokenResponseDTO(String accessToken, UserResponseDTO user){
        
        return TokenResponseDTO.builder()
                .accessToken(accessToken)
                .user(user)
                .build();
    }
}
