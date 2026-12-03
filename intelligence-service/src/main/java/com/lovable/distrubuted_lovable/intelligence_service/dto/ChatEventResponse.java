package com.lovable.distrubuted_lovable.intelligence_service.dto;


import com.lovable.distrubuted_lovable.common_lib.enums.ChatEventType;

public record ChatEventResponse(
        Long id,
        ChatEventType type,
        Integer sequenceOrder,
        String content,
        String filePath,
        String metadata
)
{
}
