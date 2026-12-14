package gestionAssociations.mapper;

import gestionAssociations.dto.AiToolExecutionDto;
import gestionAssociations.entity.AiToolExecutionEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface AiToolExecutionMapper {

    @Mapping(target = "messageId", source = "message.id")
    @Mapping(target = "errorMessage", ignore = true)
    AiToolExecutionDto toDto(AiToolExecutionEntity entity);
}