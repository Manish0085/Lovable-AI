package com.lovable.lovable_ai.service;

import com.lovable.lovable_ai.dto.subscription.PlanLimitResponse;
import com.lovable.lovable_ai.dto.subscription.UsageTodayResponse;

import java.util.UUID;

public interface UsageService {

    void recordTokenUsage(UUID userId, int actualTokens);

    void checkDailyTokensUsage();
}
