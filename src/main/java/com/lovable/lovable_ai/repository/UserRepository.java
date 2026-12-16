package com.lovable.lovable_ai.repository;

import com.lovable.lovable_ai.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository for managing application users.
 *
 * Provides database operations for user registration,
 * authentication, retrieval, and account management.
 */
public interface UserRepository extends JpaRepository<User, UUID> {

    /**
     * Retrieves a user using their username.
     *
     * @param username username associated with the account
     * @return optional matching user
     */
    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);

    Optional<User> findByStripeCustomerId(String stripeCustomerId);
}