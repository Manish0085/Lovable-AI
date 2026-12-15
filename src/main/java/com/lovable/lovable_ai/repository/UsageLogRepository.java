package com.lovable.lovable_ai.repository;

import com.lovable.lovable_ai.entity.UsageLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UsageLogRepository extends JpaRepository<UsageLog, UUID> {
    Optional<UsageLog> findByUserIdAndDate(UUID userId, LocalDate today);

}
