package com.nexusops.backend.modules.organization.repository;

import com.nexusops.backend.modules.organization.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {
    // This allows us to search the database by email when they try to log in
    Optional<User> findByEmail(String email);
}