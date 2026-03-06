package org.auth.auth_backend.mapper;

import org.auth.auth_backend.dtos.UserRequestDTO;
import org.auth.auth_backend.dtos.UserResponseDTO;
import org.auth.auth_backend.models.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public User toEntity(UserRequestDTO userRequestDTO) {
        return User.builder()
                .email(userRequestDTO.email())
                .password(userRequestDTO.password())
                .firstName(userRequestDTO.firstName())
                .lastName(userRequestDTO.lastName())
                .profilePictureUrl(userRequestDTO.profilePictureUrl())
                .gender(userRequestDTO.gender())
                .build();
    }

    public UserResponseDTO toResponseDTO(User user) {
        return UserResponseDTO.builder()
            .id(user.getId().toString())
            .email(user.getEmail())
            .firstName(user.getFirstName())
            .lastName(user.getLastName())
            .profilePictureUrl(user.getProfilePictureUrl())
            .provider(user.getProvider().toString())
            .gender(user.getGender())
            .isEnable(user.isEnabled())
            .build() ;
    }
}
