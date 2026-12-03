package com.lovable.distrubuted_lovable.common_lib.event;

import lombok.Builder;

@Builder
public record FileStoreResponseEvent (
        String sagaId,
        boolean success,
        String errorMessage,
        Long projectId
){
}
