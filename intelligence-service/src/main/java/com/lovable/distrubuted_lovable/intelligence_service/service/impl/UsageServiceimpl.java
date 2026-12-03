package com.lovable.distrubuted_lovable.intelligence_service.service.impl;


import com.lovable.distrubuted_lovable.common_lib.dto.PlanDto;
import com.lovable.distrubuted_lovable.common_lib.security.AuthUtil;
import com.lovable.distrubuted_lovable.intelligence_service.client.AccountClient;
import com.lovable.distrubuted_lovable.intelligence_service.entity.UsageLog;
import com.lovable.distrubuted_lovable.intelligence_service.repository.UsageLogRepository;
import com.lovable.distrubuted_lovable.intelligence_service.service.UsageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;

@RequiredArgsConstructor
@Service
public class UsageServiceimpl implements UsageService {


    private final UsageLogRepository usageLogRepository;
    private final AuthUtil authUtil;
    private final AccountClient accountClient;

    @Override
    public void recordTokenUssage(Long userId, int actualTokens) {
        LocalDate today=LocalDate.now();
        UsageLog todayLog=usageLogRepository.findByUserIdAndDate(userId,today).orElseGet(()->createNewDailyLog(userId,today));

        todayLog.setTokenUsed(todayLog.getTokenUsed()+actualTokens);
        usageLogRepository.save(todayLog);
    }

    @Override
    public void checkDailyTokenUsage() {
        Long userId=authUtil.getCurrentUserId();
        PlanDto plan=accountClient.getCurrentSubscribedPlanByUser();

        LocalDate today=LocalDate.now();
        UsageLog todayLog=usageLogRepository.findByUserIdAndDate(userId,today).orElseGet(()->createNewDailyLog(userId,today));
        if(plan.unlimitedAi())
        {
           return;
        }
        int currentUsage=todayLog.getTokenUsed();
        int limit=plan.maxTokensPerDay();
        if(currentUsage>=limit)
        {
                throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,"Daily limit reached , upgrade now");
        }
    }

    private UsageLog createNewDailyLog(Long userId,LocalDate date)
    {
        UsageLog nearLog=UsageLog.builder()
                .userId(userId)
                .date(date)
                .tokenUsed(0)
                .build();
        return usageLogRepository.save(nearLog);
    }
}
