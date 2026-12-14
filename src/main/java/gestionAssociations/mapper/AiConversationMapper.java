package gestionAssociations.mapper;

import gestionAssociations.dto.AiConversationDto;
import gestionAssociations.entity.AiConversationEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface AiConversationMapper {

    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "associationId", source = "association.id")
    AiConversationDto toDto(AiConversationEntity entity);
}