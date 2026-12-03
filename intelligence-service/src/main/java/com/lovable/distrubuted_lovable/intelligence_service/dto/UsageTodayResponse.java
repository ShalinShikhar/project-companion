package com.lovable.distrubuted_lovable.intelligence_service.dto;

public record UsageTodayResponse(
        Integer tokenUsed,
        Integer tokenLimit,
        Integer previewRunning,
        Integer previewsLimit
) {
}
