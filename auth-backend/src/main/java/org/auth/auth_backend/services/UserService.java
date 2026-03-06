package org.auth.auth_backend.services;

import java.util.List;
import java.util.UUID;

import javax.management.relation.RoleNotFoundException;

import org.auth.auth_backend.dtos.UserRequestDTO;
import org.auth.auth_backend.dtos.UserResponseDTO;
import org.auth.auth_backend.dtos.UserUpdateRequestDTO;
import org.auth.auth_backend.exceptions.UserNotFoundException;

public interface UserService {
    // Get all users
    List<UserResponseDTO> getAllUsers() throws UserNotFoundException;

    // Get user Details by id
    UserResponseDTO getUserDetails(UUID id) throws UserNotFoundException;

    // Get user Details by email
    UserResponseDTO getUserDetailsByEmail(String email) throws UserNotFoundException;

    // Create new user
    UserResponseDTO createUser(UserRequestDTO entity) throws RoleNotFoundException;

    // Update user details
    UserResponseDTO updateUser(UUID id, UserUpdateRequestDTO entity) throws UserNotFoundException;

    // Delete user by id
    void deleteUser(UUID id) throws UserNotFoundException;


}
