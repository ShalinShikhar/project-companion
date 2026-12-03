package com.lovable.distrubuted_lovable.intelligence_service.mapper;


import com.lovable.distrubuted_lovable.intelligence_service.dto.ChatResponse;
import com.lovable.distrubuted_lovable.intelligence_service.entity.ChatMessage;
import org.mapstruct.Mapper;


import java.util.List;

@Mapper(componentModel = "spring")
public interface ChatMapper {

    List<ChatResponse> fromListOfChatMessage(List<ChatMessage> chatMessageList);
}
