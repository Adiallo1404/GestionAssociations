package gestionAssociations.mapper;

import gestionAssociations.dto.AiMessageDto;
import gestionAssociations.entity.AiMessageEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface AiMessageMapper {

    @Mapping(target = "conversationId", source = "conversation.id")
    AiMessageDto toDto(AiMessageEntity entity);
}