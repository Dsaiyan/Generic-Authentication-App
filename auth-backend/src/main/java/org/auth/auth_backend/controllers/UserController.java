package org.auth.auth_backend.controllers;

import java.util.List;
import java.util.UUID;

import javax.management.relation.RoleNotFoundException;

import org.auth.auth_backend.dtos.UserRequestDTO;
import org.auth.auth_backend.dtos.UserResponseDTO;
import org.auth.auth_backend.dtos.UserUpdateRequestDTO;
import org.auth.auth_backend.exceptions.UserNotFoundException;
import org.auth.auth_backend.helper.ValidUUIDChecker;
import org.auth.auth_backend.services.Implementations.UserServiceImplementation;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;


@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {
    private final UserServiceImplementation userService ;
    private final ValidUUIDChecker uuidChecker ;

    // Get all users
    @GetMapping("")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserResponseDTO>> getAllUsers() throws UserNotFoundException {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    // Get user Details by id
    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDTO> getUserDetails(
            @PathVariable String id) throws UserNotFoundException {
        //check if id is valid UUID
        if(uuidChecker.isValidUUID(id)) {
            throw new UserNotFoundException("Invalid UUID format: " + id);
        }
        //fetch user details
        return ResponseEntity.ok(userService.getUserDetails(UUID.fromString(id)));
    }

    // Create new user
    @PostMapping("")
    public ResponseEntity<UserResponseDTO> createUser(
            @Valid @RequestBody UserRequestDTO requestDTO) throws RoleNotFoundException {
        return ResponseEntity.ok(userService.createUser(requestDTO));
    }

    // Update user details
    @PutMapping("/{id}")
    public ResponseEntity<UserResponseDTO> updateUser(
            @PathVariable String id,
            @Valid @RequestBody UserUpdateRequestDTO requestDTO) throws UserNotFoundException {
        if(uuidChecker.isValidUUID(id)) {
            throw new UserNotFoundException("Invalid UUID format: " + id);
        }
        return ResponseEntity.ok(userService.updateUser(UUID.fromString(id), requestDTO));
    }

    // Delete user
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(
            @PathVariable String id) throws UserNotFoundException {
        if(uuidChecker.isValidUUID(id)) {
            throw new UserNotFoundException("Invalid UUID format: " + id);
        }
        userService.deleteUser(UUID.fromString(id));
        return ResponseEntity.ok().build();
    }
}