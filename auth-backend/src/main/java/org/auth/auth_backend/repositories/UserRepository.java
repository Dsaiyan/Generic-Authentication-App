package org.auth.auth_backend.repositories;

import org.auth.auth_backend.models.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {
    //Find by Email
    Optional<User> findByEmail(String email);
    
}
