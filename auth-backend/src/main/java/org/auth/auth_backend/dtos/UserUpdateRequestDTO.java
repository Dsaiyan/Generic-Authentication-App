package org.auth.auth_backend.dtos;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UserUpdateRequestDTO(
    @Size(min = 6, max = 64, message = "Password must be between 6 and 64 characters")
    @Pattern(
        regexp = "^(?=.*\\d)(?=.*[a-z])(?=.*[A-Z])(?=.*[^a-zA-Z0-9]).{6,64}$",
        message = "Password must contain at least one digit, one lowercase letter, one uppercase letter, and one special character"
    )
    String password,
    
    @Size(min = 2, max = 50)
    String firstName,
    
    @Size(min = 2, max = 50)
    String lastName,

    String profilePictureUrl,

    @Pattern(regexp = "^(Male|Female|Other)$")
    String gender
) {
}
