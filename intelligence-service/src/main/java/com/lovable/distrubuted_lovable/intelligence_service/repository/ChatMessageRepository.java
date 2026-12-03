package com.lovable.distrubuted_lovable.intelligence_service.repository;


import com.lovable.distrubuted_lovable.intelligence_service.entity.ChatMessage;
import com.lovable.distrubuted_lovable.intelligence_service.entity.ChatSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ChatMessageRepository extends JpaRepository <ChatMessage,Long>{

    @Query("""
           SELECT DISTINCT m FROM ChatMessage m LEFT JOIN FETCH m.events e WHERE m.chatSession= :chatSession
           ORDER BY m.createdAt ASC , e.sequenceOrder
           """)
    List<ChatMessage> findByChatSession(ChatSession chatSession);


}
