package com.lovable.lovable_ai.mapper;

import com.lovable.lovable_ai.dto.subscription.PlanResponse;
import com.lovable.lovable_ai.dto.subscription.SubscriptionResponse;
import com.lovable.lovable_ai.entity.Plan;
import com.lovable.lovable_ai.entity.Subscription;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface SubscriptionMapper {

    SubscriptionResponse toSubscriptionResponse(Subscription subscription);

    PlanResponse toPlanResponse(Plan plan);
}
