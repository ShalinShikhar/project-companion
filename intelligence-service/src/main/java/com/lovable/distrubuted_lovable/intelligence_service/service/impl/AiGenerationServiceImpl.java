package com.lovable.distrubuted_lovable.intelligence_service.service.impl;


import com.lovable.distrubuted_lovable.common_lib.enums.ChatEventStatus;
import com.lovable.distrubuted_lovable.common_lib.enums.ChatEventType;
import com.lovable.distrubuted_lovable.common_lib.enums.MessageRole;
import com.lovable.distrubuted_lovable.common_lib.event.FileStoreRequestEvent;
import com.lovable.distrubuted_lovable.common_lib.security.AuthUtil;
import com.lovable.distrubuted_lovable.intelligence_service.client.WorkspaceClient;
import com.lovable.distrubuted_lovable.intelligence_service.dto.StreamResponse;
import com.lovable.distrubuted_lovable.intelligence_service.entity.ChatEvent;
import com.lovable.distrubuted_lovable.intelligence_service.entity.ChatMessage;
import com.lovable.distrubuted_lovable.intelligence_service.entity.ChatSession;
import com.lovable.distrubuted_lovable.intelligence_service.entity.ChatSessionId;
import com.lovable.distrubuted_lovable.intelligence_service.llm.LlmResponseParser;
import com.lovable.distrubuted_lovable.intelligence_service.llm.PromptUtil;
import com.lovable.distrubuted_lovable.intelligence_service.llm.advisors.FileTreeContextAdvisor;
import com.lovable.distrubuted_lovable.intelligence_service.llm.tools.CodeGenerationTools;
import com.lovable.distrubuted_lovable.intelligence_service.repository.ChatEventRepository;
import com.lovable.distrubuted_lovable.intelligence_service.repository.ChatMessageRepository;
import com.lovable.distrubuted_lovable.intelligence_service.repository.ChatSessionRepository;
import com.lovable.distrubuted_lovable.intelligence_service.service.AiGenerationService;
import com.lovable.distrubuted_lovable.intelligence_service.service.UsageService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.metadata.Usage;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.scheduler.Schedulers;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@FieldDefaults(makeFinal = true,level = AccessLevel.PRIVATE)
@RequiredArgsConstructor
@Slf4j
public class AiGenerationServiceImpl implements AiGenerationService {

    ChatClient chatClient;
    AuthUtil authUtil;
    FileTreeContextAdvisor fileTreeContextAdvisor;
    LlmResponseParser llmResponseParser;
    ChatSessionRepository chatSessionRepository;
    ChatMessageRepository chatMessageRepository;
    ChatEventRepository chatEventRepository;
    UsageService usageService;
    WorkspaceClient workspaceClient;
    KafkaTemplate<String ,Object> kafkaTemplate;
    private static final Pattern FILE_TAG_PATTERN = Pattern.compile("<file path=\"([^\"]+)\">(.*?)</file>", Pattern.DOTALL);

    @Override
    @PreAuthorize("@security.canEditProject(#projectId)")
    public Flux<StreamResponse> streamResponse(String message, Long projectId) {
        usageService.checkDailyTokenUsage();
        Long userId=authUtil.getCurrentUserId();
        ChatSession chatSession=createChatSessionIfNotExist(projectId,userId);
        Map<String,Object> advisorParam= Map.of(
                "userId",userId,
                "projectId",projectId
        );
        StringBuilder fullResponseBuffer=new StringBuilder();
        CodeGenerationTools codeGenerationTools=new CodeGenerationTools(workspaceClient,projectId);
        AtomicReference<Long> startTime=new AtomicReference<>(System.currentTimeMillis());
        AtomicReference<Long> endTime=new AtomicReference<>(null);
        AtomicReference<Usage> usageRef=new AtomicReference<>();
        return chatClient.prompt().system(PromptUtil.CODE_GENERATION_SYSTEM_PROMPT)
                .user(message)
                .tools(codeGenerationTools)
                .advisors(
                        advisorSpec -> {
                            advisorSpec.params(advisorParam);
                            advisorSpec.advisors(fileTreeContextAdvisor);
                        }
                )
                .stream()
                .chatResponse()
                .doOnNext(chatResponse -> {
                    String content=chatResponse.getResult().getOutput().getText();
                    if(content!=null && !content.isEmpty() && endTime.get()==null) {
                        endTime.set(System.currentTimeMillis());
                    }
                    if(chatResponse.getMetadata().getUsage()!=null)
                    {
                          usageRef.set(chatResponse.getMetadata().getUsage());
                    }
                    fullResponseBuffer.append(content);
                })
                .doOnComplete(()->{
                    Schedulers.boundedElastic().schedule(
                            ()->{
                                long duration=(endTime.get()-startTime.get())/1000;
                                parseAndSaveFiles(fullResponseBuffer.toString(),projectId);
                                finalizeChat(message,chatSession,fullResponseBuffer.toString(),duration,usageRef.get(),userId);
                            }
                    );

                })
                .doOnError(error->log.error("Error during AI streaming for projectId={}",
                        projectId, error))
                .map(chatResponse -> {
                    String text=chatResponse.getResult().getOutput().getText();
                    return new StreamResponse(text!=null ? text : "");
                });

    }
    private void finalizeChat(String userMessage, ChatSession chatSession,String fullText,long duration,Usage usage,Long userId){
        Long projectId=chatSession.getId().getProjectId();
        //save token usage
        if(usage!=null)
        {
            int totalToken=usage.getTotalTokens();
            usageService.recordTokenUssage(chatSession.getId().getUserId(), totalToken);
        }

        //save the user message
        chatMessageRepository.save(
                ChatMessage.builder()
                        .chatSession(chatSession)
                        .role(MessageRole.USER)
                        .content(userMessage)
                        .tokensUsed(usage.getPromptTokens())
                        .build()
        );
        ChatMessage assistantChatMessage=ChatMessage.builder()
                .role(MessageRole.ASSISTANT)
                .content("Assistant Message Here.....")
                .chatSession(chatSession)
                .tokensUsed(usage.getCompletionTokens())
                .build();
        assistantChatMessage=chatMessageRepository.save(assistantChatMessage);
        List<ChatEvent> chatEventList=    llmResponseParser.parseChatEvents(fullText,assistantChatMessage);
        chatEventList.addFirst(ChatEvent.builder().chatEventType(ChatEventType.THOUGHT).status(ChatEventStatus.CONFIRMED).chatMessage(assistantChatMessage).content("thought for "+duration+"s").sequenceOrder(0).build());
//        chatEventList.stream().filter(e->e.getChatEventType()== ChatEventType.FILE_EDIT).forEach(e->projectFileService.saveFile(projectId,e.getFilePath(),e.getContent()));
        chatEventList.stream().filter(e->e.getChatEventType()== ChatEventType.FILE_EDIT).forEach(e->{
            String sagaId= UUID.randomUUID().toString();
            e.setSagaId(sagaId);
            FileStoreRequestEvent fileStoreRequestEvent =new FileStoreRequestEvent(projectId,sagaId,e.getFilePath(),e.getContent(),userId);
            log.info("Storage request event sent: {}",e.getFilePath());
            kafkaTemplate.send("file-storage-event","project-"+projectId, fileStoreRequestEvent);
        });
        chatEventRepository.saveAll(chatEventList);


    }
    private void parseAndSaveFiles(String fullResponse, Long projectId) {
//            String dummy= """
//                    <message>I'm going to read the files and genrate the code</message>
//                    <file path="">
//                        import App from './App.jsx'
//                        ......
//                    </files>
//                    message>I'm going to read the files and genrate the code</message>
//                    <file path="">
//                        import App from './App.jsx'
//                        ......
//                    </files>
//                    """;


        Matcher matcher=FILE_TAG_PATTERN.matcher(fullResponse);

        while(matcher.find()){
            String filePath = matcher.group(1);
            String fileContent = matcher.group(2);
//            projectFileService.saveFile(projectId,filePath,fileContent);
        }

    }

    private ChatSession createChatSessionIfNotExist(Long projectId, Long userId) {
        ChatSessionId chatSessionId=new ChatSessionId(projectId,userId);
        ChatSession chatSession=chatSessionRepository.findById(chatSessionId).orElse(null);

        if(chatSession==null)
        {

            chatSession=ChatSession.builder()
                    .id(chatSessionId)
                    .build();

            chatSession=chatSessionRepository.save(chatSession);
        }
        return chatSession;


    }
}
