package com.lovable.lovable_ai.service.impl;

import com.lovable.lovable_ai.dto.subscription.PlanLimitResponse;
import com.lovable.lovable_ai.dto.subscription.PlanResponse;
import com.lovable.lovable_ai.dto.subscription.SubscriptionResponse;
import com.lovable.lovable_ai.dto.subscription.UsageTodayResponse;
import com.lovable.lovable_ai.entity.UsageLog;
import com.lovable.lovable_ai.repository.UsageLogRepository;
import com.lovable.lovable_ai.security.AuthUtil;
import com.lovable.lovable_ai.service.SubscriptionService;
import com.lovable.lovable_ai.service.UsageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UsageServiceImpl implements UsageService {


    private final UsageLogRepository usageLogRepository;
    private final AuthUtil authUtil;
    private final SubscriptionService subscriptionService;

    @Override
    public void recordTokenUsage(UUID userId, int actualTokens) {
        LocalDate today = LocalDate.now();

        UsageLog todayLog = usageLogRepository.findByUserIdAndDate(userId, today)
                .orElseGet(() -> createNewDailyLog(userId, today));

        todayLog.setTokensUsed(todayLog.getTokensUsed() + actualTokens);
        usageLogRepository.save(todayLog);
    }

    @Override
    public void checkDailyTokensUsage() {
        UUID userId = authUtil.getCurrentUserId();
        SubscriptionResponse mySubscription = subscriptionService.getMySubscription();
        PlanResponse plan = mySubscription.plan();

        LocalDate today = LocalDate.now();

        UsageLog todayLog = usageLogRepository.findByUserIdAndDate(userId, today)
                .orElseGet(() -> createNewDailyLog(userId, today));

        int currentUsage = todayLog.getTokensUsed();
        int limit = plan.maxTokenPerDay();

        if (plan.unlimitedAi())
            return;


        if (currentUsage >= limit) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
                    "Daily limit reached, Upgrade now");
        }
    }

    private UsageLog createNewDailyLog(UUID userId, LocalDate date){
        UsageLog newLog = UsageLog.builder()
                .userId(userId)
                .date(date)
                .tokensUsed(0)
                .build();

        return usageLogRepository.save(newLog);
    }
}
