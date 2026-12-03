package com.lovable.distrubuted_lovable.account_service.dto.subscription;

import com.lovable.distrubuted_lovable.common_lib.dto.PlanDto;

import java.time.Instant;

public record SubscriptionResponse(
        PlanDto plan,
        String status,
        Instant currentPeriodEnd,
        Long tokensUsedThisCycle
) {

}
