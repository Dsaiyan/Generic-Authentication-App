package org.auth.auth_backend.dtos;

import lombok.Builder;


@Builder
public record UserResponseDTO(
        String id,
        String email,
        String firstName,
        String lastName,
        String profilePictureUrl,
        String provider,
        Boolean isEnable,
        String gender
){}
