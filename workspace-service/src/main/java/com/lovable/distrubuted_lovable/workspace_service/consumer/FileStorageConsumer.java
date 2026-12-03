package com.lovable.distrubuted_lovable.workspace_service.consumer;

import com.lovable.distrubuted_lovable.common_lib.event.FileStoreRequestEvent;
import com.lovable.distrubuted_lovable.common_lib.event.FileStoreResponseEvent;
import com.lovable.distrubuted_lovable.workspace_service.entity.ProcessedEvents;
import com.lovable.distrubuted_lovable.workspace_service.repository.ProcessedEventRepository;
import com.lovable.distrubuted_lovable.workspace_service.service.ProjectFileService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@Slf4j
@RequiredArgsConstructor
public class FileStorageConsumer {

    private final ProjectFileService projectFileService;
    private final ProcessedEventRepository processedEventRepository;
    private final KafkaTemplate<String,Object> kafkaTemplate;

    @Transactional
    @KafkaListener(topics ="file-storage-event",groupId = "workspace-group")
    public void consumeFileEvent(FileStoreRequestEvent fileStoreRequestEvent)
    {
        //idompotency
        if(processedEventRepository.existsById(fileStoreRequestEvent.sagaId()))
        {
            log.info("Duplicate Saga detected : {} . Resending previous Acks.",fileStoreRequestEvent.sagaId());
            sendMessage(fileStoreRequestEvent,true,null);
            return;
        }
        try{
            log.info("Saving file: {}", fileStoreRequestEvent.filePath());
            projectFileService.saveFile(fileStoreRequestEvent.projectId(), fileStoreRequestEvent.filePath(), fileStoreRequestEvent.content());
            processedEventRepository.save(new ProcessedEvents(fileStoreRequestEvent.sagaId(), LocalDateTime.now()));
            sendMessage(fileStoreRequestEvent,true,null);
        }
        catch (Exception e){
            log.error("Error saving file: {}",e.getMessage());
            sendMessage(fileStoreRequestEvent,false,e.getMessage());
        }



    }

    private void sendMessage(FileStoreRequestEvent fileStoreRequestEvent, boolean success, String error) {
        FileStoreResponseEvent responseEvent= FileStoreResponseEvent.builder().sagaId(fileStoreRequestEvent.sagaId()).projectId(fileStoreRequestEvent.projectId()).success(success).errorMessage(error).build();
        kafkaTemplate.send("file-store-responses",responseEvent);
    }
}
