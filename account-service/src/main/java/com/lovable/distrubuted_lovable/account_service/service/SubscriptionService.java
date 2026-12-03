package com.lovable.distrubuted_lovable.account_service.service;



import com.lovable.distrubuted_lovable.account_service.dto.subscription.SubscriptionResponse;
import com.lovable.distrubuted_lovable.common_lib.dto.PlanDto;
import com.lovable.distrubuted_lovable.common_lib.enums.SubscriptionStatus;

import java.time.Instant;

public interface SubscriptionService {
    void renewSubscriptionPeriod(String subId, Instant periodStart, Instant periodEnd);

    SubscriptionResponse getCurrentSubscription();

    void activateSubscription(Long userId, Long planId, String subscriptionId, String customerId);

    void updateSubscription(String subscriptionId, SubscriptionStatus status, Instant periodStart, Instant periodEnd, Long planId, Boolean cancelAtPeriodEnd);

    void cancelSubscription(String id);

    void markSubscriptionPastDue(String subId);

    PlanDto getCurrentSubscribedPlanByUser();
}
