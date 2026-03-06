package org.auth.auth_backend.dtos;

import lombok.Builder;

@Builder
public record TokenResponseDTO(
        String accessToken,
        UserResponseDTO user
) {}
