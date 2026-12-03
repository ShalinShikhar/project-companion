package com.lovable.distrubuted_lovable.intelligence_service.entity;

import jakarta.persistence.Embeddable;
import lombok.*;

@AllArgsConstructor
@RequiredArgsConstructor
@Builder
@ToString
@Embeddable
@Getter
@Setter
public class ChatSessionId {
    Long projectId;
    Long userId;
}
