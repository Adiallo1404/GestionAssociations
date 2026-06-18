package gestionAssociations.mapper;

import gestionAssociations.dto.EmailEnvoyeDto;
import gestionAssociations.entity.EmailEnvoyeEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface EmailEnvoyeMapper {

    @Mapping(source = "association.id", target = "associationId")
    EmailEnvoyeDto toDto(EmailEnvoyeEntity entity);

    @Mapping(target = "id",          ignore = true)
    @Mapping(target = "dateEnvoi",   ignore = true)
    @Mapping(target = "association", ignore = true)
    EmailEnvoyeEntity toEntity(EmailEnvoyeDto dto);

    // Updates modifiable fields only.
    // id, dateEnvoi, and association are preserved.
    @Mapping(target = "id",          ignore = true)
    @Mapping(target = "dateEnvoi",   ignore = true)
    @Mapping(target = "association", ignore = true)
    void updateEntity(EmailEnvoyeDto dto, @MappingTarget EmailEnvoyeEntity entity);
}