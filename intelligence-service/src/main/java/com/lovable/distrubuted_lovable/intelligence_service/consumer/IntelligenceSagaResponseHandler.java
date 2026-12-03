package com.lovable.distrubuted_lovable.intelligence_service.consumer;

import com.lovable.distrubuted_lovable.common_lib.enums.ChatEventStatus;
import com.lovable.distrubuted_lovable.common_lib.event.FileStoreResponseEvent;
import com.lovable.distrubuted_lovable.intelligence_service.repository.ChatEventRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class IntelligenceSagaResponseHandler {

    private final ChatEventRepository chatEventRepository;

    @Transactional
    @KafkaListener(topics = "file-store-responses",groupId = "intelligence-group")
    public void handleSagaResponse(FileStoreResponseEvent responseEvent)
    {
        chatEventRepository.findBySagaId(responseEvent.sagaId()).ifPresent(event->{
                if(!ChatEventStatus.PENDING.equals(event.getStatus())){
                    log.info("Response for SAGA {} alreafy hamdl;ed. skipping",responseEvent.sagaId());
                    return;
                }
                if(responseEvent.success())
                {
                    event.setStatus(ChatEventStatus.CONFIRMED);
                    log.info("Saga {} CONFIRMED",responseEvent.sagaId());
                }else{
                    log.error("Saga {} FAILED. Deleting event", responseEvent.sagaId());
                    event.setStatus(ChatEventStatus.FAILED);
                }
        });
    }
}
