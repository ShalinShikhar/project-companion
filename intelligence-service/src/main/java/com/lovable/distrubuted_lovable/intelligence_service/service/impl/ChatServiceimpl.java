package com.lovable.distrubuted_lovable.intelligence_service.service.impl;


import com.lovable.distrubuted_lovable.common_lib.security.AuthUtil;
import com.lovable.distrubuted_lovable.intelligence_service.dto.ChatResponse;
import com.lovable.distrubuted_lovable.intelligence_service.entity.ChatMessage;
import com.lovable.distrubuted_lovable.intelligence_service.entity.ChatSession;
import com.lovable.distrubuted_lovable.intelligence_service.entity.ChatSessionId;
import com.lovable.distrubuted_lovable.intelligence_service.mapper.ChatMapper;
import com.lovable.distrubuted_lovable.intelligence_service.repository.ChatMessageRepository;
import com.lovable.distrubuted_lovable.intelligence_service.repository.ChatSessionRepository;
import com.lovable.distrubuted_lovable.intelligence_service.service.ChatService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ChatServiceimpl implements ChatService {

    private final ChatMessageRepository chatMessageRepository;
    private final AuthUtil authUtil;
    private final ChatSessionRepository chatSessionRepository;
    private final ChatMapper chatMapper;

    @Override
    public List<ChatResponse> getProjectChatHistory(Long projectId) {
        Long userId=authUtil.getCurrentUserId();
        ChatSession chatSession=chatSessionRepository.getReferenceById(new ChatSessionId(projectId,userId));
        List<ChatMessage> chatMessageList=chatMessageRepository.findByChatSession(chatSession);
        return chatMapper.fromListOfChatMessage(chatMessageList);
    }
}
