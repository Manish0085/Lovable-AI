package com.lovable.lovable_ai.repository;

import aj.org.objectweb.asm.commons.Remapper;
import com.lovable.lovable_ai.entity.Plan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface PlanRepository extends JpaRepository<Plan, UUID> {
    Optional<Plan> findByStripePlanId(String id);
}
