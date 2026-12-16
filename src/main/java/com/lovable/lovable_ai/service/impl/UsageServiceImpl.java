
package com.lovable.lovable_ai.service.impl;

import com.lovable.lovable_ai.dto.subscription.PlanResponse;
import com.lovable.lovable_ai.dto.subscription.SubscriptionResponse;
import com.lovable.lovable_ai.entity.UsageLog;
import com.lovable.lovable_ai.repository.UsageLogRepository;
import com.lovable.lovable_ai.security.AuthUtil;
import com.lovable.lovable_ai.service.SubscriptionService;
import com.lovable.lovable_ai.service.UsageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Manages daily AI token consumption and subscription-based usage limits.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UsageServiceImpl implements UsageService {

    private final UsageLogRepository usageLogRepository;
    private final AuthUtil authUtil;
    private final SubscriptionService subscriptionService;

    /**
     * Records the actual token consumption for a user.
     *
     * @param userId user identifier
     * @param actualTokens number of tokens consumed
     */
    @Override
    @Transactional
    public void recordTokenUsage(UUID userId, int actualTokens) {

        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }

        if (actualTokens < 0) {
            throw new IllegalArgumentException(
                    "Token usage cannot be negative"
            );
        }

        if (actualTokens == 0) {
            log.debug("Skipping zero-token usage record for user: {}", userId);
            return;
        }

        LocalDate today = LocalDate.now();

        UsageLog todayLog = usageLogRepository
                .findByUserIdAndDate(userId, today)
                .orElseGet(() -> createNewDailyLog(userId, today));

        int updatedUsage;

        try {
            updatedUsage = Math.addExact(
                    todayLog.getTokensUsed(),
                    actualTokens
            );
        } catch (ArithmeticException ex) {
            log.error(
                    "Token usage overflow for user: {}",
                    userId,
                    ex
            );

            throw new IllegalStateException(
                    "Unable to record token usage",
                    ex
            );
        }

        todayLog.setTokensUsed(updatedUsage);

        usageLogRepository.save(todayLog);

        log.info(
                "AI token usage recorded. User: {}, Tokens added: {}, Daily total: {}",
                userId,
                actualTokens,
                updatedUsage
        );
    }

    /**
     * Checks whether the authenticated user has remaining daily AI tokens.
     *
     * @throws ResponseStatusException when the daily limit is exhausted
     */
    @Override
    @Transactional(readOnly = true)
    public void checkDailyTokensUsage() {

        UUID userId = authUtil.getCurrentUserId();

        SubscriptionResponse subscription =
                subscriptionService.getMySubscription();

        if (subscription == null || subscription.plan() == null) {
            log.error(
                    "Unable to determine subscription plan for user: {}",
                    userId
            );

            throw new IllegalStateException(
                    "Unable to determine the user's subscription plan"
            );
        }

        PlanResponse plan = subscription.plan();

        // Unlimited plans do not require daily token checks.
        if (plan.unlimitedAi()) {
            log.debug(
                    "Unlimited AI usage enabled for user: {}",
                    userId
            );

            return;
        }

        LocalDate today = LocalDate.now();

        // Do not create a usage record just to check the quota.
        int currentUsage = usageLogRepository
                .findByUserIdAndDate(userId, today)
                .map(UsageLog::getTokensUsed)
                .orElse(0);

        int dailyLimit = plan.maxTokenPerDay();

        log.debug(
                "Checking daily AI usage. User: {}, Used: {}, Limit: {}",
                userId,
                currentUsage,
                dailyLimit
        );

        if (dailyLimit <= 0 || currentUsage >= dailyLimit) {

            log.warn(
                    "Daily AI token limit reached. User: {}, Used: {}, Limit: {}",
                    userId,
                    currentUsage,
                    dailyLimit
            );

            throw new ResponseStatusException(
                    HttpStatus.TOO_MANY_REQUESTS,
                    "Daily AI usage limit reached. Please upgrade your plan."
            );
        }
    }

    /**
     * Creates a new daily usage record for a user.
     */
    private UsageLog createNewDailyLog(UUID userId, LocalDate date) {

        UsageLog newLog = UsageLog.builder()
                .userId(userId)
                .date(date)
                .tokensUsed(0)
                .build();

        return usageLogRepository.save(newLog);
    }
}
