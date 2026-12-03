package com.lovable.distrubuted_lovable.intelligence_service.dto;



import com.lovable.distrubuted_lovable.common_lib.enums.MessageRole;

import java.time.Instant;
import java.util.List;

public record ChatResponse(
        Long id,
        MessageRole role,
        List<ChatEventResponse> events,
        String content,
        Integer tokenUsed,
        Instant createdAt


) {
}
