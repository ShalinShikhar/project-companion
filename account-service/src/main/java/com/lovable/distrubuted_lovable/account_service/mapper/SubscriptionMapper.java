package com.lovable.distrubuted_lovable.account_service.mapper;

import com.lovable.distrubuted_lovable.account_service.dto.subscription.SubscriptionResponse;
import com.lovable.distrubuted_lovable.account_service.entity.Plan;
import com.lovable.distrubuted_lovable.account_service.entity.Subscription;
import com.lovable.distrubuted_lovable.common_lib.dto.PlanDto;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface SubscriptionMapper {

    SubscriptionResponse toSubscriptionResponse(Subscription subscription);

    PlanDto toPlanResponse(Plan plan);
}
