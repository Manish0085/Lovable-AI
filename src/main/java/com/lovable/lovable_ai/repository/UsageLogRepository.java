package com.lovable.lovable_ai.repository;

import com.lovable.lovable_ai.entity.UsageLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for managing daily user usage records.
 *
 * Tracks resource consumption, such as AI tokens, for individual users.
 */
public interface UsageLogRepository extends JpaRepository<UsageLog, UUID> {

    /**
     * Retrieves a user's usage record for a specific date.
     *
     * @param userId user identifier
     * @param date date for which usage is requested
     * @return optional daily usage record
     */
    Optional<UsageLog> findByUserIdAndDate(UUID userId, LocalDate date);
}