package com.lovable.distrubuted_lovable.intelligence_service.service;





import com.lovable.distrubuted_lovable.intelligence_service.dto.ChatResponse;

import java.util.List;

public interface ChatService {

    List<ChatResponse> getProjectChatHistory(Long projectId);

}
