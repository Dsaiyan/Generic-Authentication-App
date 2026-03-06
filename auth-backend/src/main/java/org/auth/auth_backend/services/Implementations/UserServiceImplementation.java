package org.auth.auth_backend.services.Implementations;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import javax.management.relation.RoleNotFoundException;

import org.auth.auth_backend.dtos.UserRequestDTO;
import org.auth.auth_backend.dtos.UserResponseDTO;
import org.auth.auth_backend.dtos.UserUpdateRequestDTO;
import org.auth.auth_backend.exceptions.EmailExistException;
import org.auth.auth_backend.exceptions.UserNotFoundException;
import org.auth.auth_backend.mapper.UserMapper;
import org.auth.auth_backend.models.Provider;
import org.auth.auth_backend.models.Role;
import org.auth.auth_backend.models.User;
import org.auth.auth_backend.repositories.RoleRepository;
import org.auth.auth_backend.repositories.UserRepository;
import org.auth.auth_backend.services.UserService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserServiceImplementation implements UserService{
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final BCryptPasswordEncoder passwordEncoder;
    private final RoleRepository roleRepository ;

    //------------------CRUD Operations--------------------------

    // Get all users only for admin role
    @Override
    public List<UserResponseDTO> getAllUsers() throws UserNotFoundException {
        // Fetch all users from the repository
        List<User> users = userRepository.findAll();
        // If no users found, throw exception
        if(users.isEmpty()){
            throw new UserNotFoundException("No users present in the system");
        }
        // Convert List<User> to List<UserResponseDTO>
        return users.stream()
                .map(userMapper::toResponseDTO)
                .toList();
    }

    // Get user Details by id
    @Override
    public UserResponseDTO getUserDetails(UUID id) throws UserNotFoundException {
        // Fetch user by id
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not present with id: " + id));

        // Convert User to UserResponseDTO and return
        return userMapper.toResponseDTO(user);
    }

    // Get user Details by email
    @Override
    public UserResponseDTO getUserDetailsByEmail(String email) throws UserNotFoundException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not present with email: " + email));

        return userMapper.toResponseDTO(user);
    }

    // Create new user
    @Override
    @Transactional
    public UserResponseDTO createUser(UserRequestDTO requestDTO) throws RoleNotFoundException {

        //Check if user with email already exists
        Optional<User> existingUser = userRepository.findByEmail(requestDTO.email());
        if(existingUser.isPresent()){
            throw new EmailExistException("User with email " + requestDTO.email() +" already exists");
        }
        // Convert UserRequestDTO to User entity
        User user = userMapper.toEntity(requestDTO);
        // Hash the password before saving
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        // If the user is created via standard registration, set provider to LOCAL
        user.setProvider(Provider.LOCAL);
        // Fetch the Default Role "ROLE_USER" and assign to every new user
        Optional<Role> role = roleRepository.findByName("ROLE_USER") ;   
        if( role.isEmpty()){
            throw new RoleNotFoundException("ROLE_USER not present in Database");
        }     
        user.setRoles(Set.of( role.get()));
        
        // Save user to repository
        User savedUser = userRepository.save(user);
        // Convert saved User to UserResponseDTO and return
        return userMapper.toResponseDTO(savedUser);
    }

    // Update user details
    @Override
    @Transactional
    public UserResponseDTO updateUser(
            UUID id,
            UserUpdateRequestDTO requestDTO) throws UserNotFoundException {

        // Check if user exists
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not present with id: " + id));
        // if(requestDTO.email() != null && !user.getEmail().equals(requestDTO.email())){
        //     throw new UserNotFoundException("Email Id Cannot be changed");
        // }

        // Update user details from dto which are allowed to be updated
        if(requestDTO.firstName() != null ) 
            user.setFirstName(requestDTO.firstName());
        if(requestDTO.lastName() != null )
            user.setLastName(requestDTO.lastName());
        if(requestDTO.profilePictureUrl() != null)
            user.setProfilePictureUrl(requestDTO.profilePictureUrl());
        if(requestDTO.gender() != null)
            user.setGender(requestDTO.gender());
        // If password is being updated, hash it before saving
        if(requestDTO.password() != null)
            user.setPassword(passwordEncoder.encode(requestDTO.password()));
        // Save updated user to repository
        User savedUser = userRepository.save(user);
        // Return updated user as DTO
        return userMapper.toResponseDTO(savedUser);
    }

    // Delete user
    @Override
    public void deleteUser(UUID id) throws UserNotFoundException{
        // Check if user exists
        Optional<User> optionalUser = userRepository.findById(id);
        // If user not found, or already deleted, throw exception
        if(optionalUser.isEmpty() || optionalUser.get().getIsDeleted()) {
            throw new UserNotFoundException("User not present with id: " + id);
        }
        // Soft delete the user by setting isDeleted to true
        User deletedUser = optionalUser.get();
        // set user as deleted and save
        deletedUser.setIsDeleted(true);
        userRepository.save(deletedUser);
    }

    //-------------Extra Methods---------------------------------

    // Method to get provider

    // Method to assign role to user

}
