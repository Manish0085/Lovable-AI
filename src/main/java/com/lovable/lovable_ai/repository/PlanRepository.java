package com.lovable.lovable_ai.repository;

import com.lovable.lovable_ai.entity.Plan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository for managing subscription plans.
 *
 * Provides CRUD operations and custom queries for retrieving
 * plans using their Stripe identifiers.
 */
public interface PlanRepository extends JpaRepository<Plan, UUID> {

    /**
     * Finds a subscription plan using its Stripe plan identifier.
     *
     * @param id Stripe plan identifier
     * @return optional matching plan
     */
    Optional<Plan> findByStripePlanId(String id);
}