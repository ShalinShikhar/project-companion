package com.lovable.distrubuted_lovable.intelligence_service.service;

public interface UsageService {
    void recordTokenUssage(Long userId,int actualTokens);
    void checkDailyTokenUsage();
}
