package com.example.amazon_clone.repository;

import com.example.amazon_clone.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);  // Return Optional, not null
    boolean existsByEmail(String email);       // Useful for validation
}