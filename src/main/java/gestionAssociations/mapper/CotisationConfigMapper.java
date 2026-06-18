package gestionAssociations.mapper;

import gestionAssociations.dto.CotisationConfigDto;
import gestionAssociations.entity.CotisationConfigEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CotisationConfigMapper {

    @Mapping(source = "association.id", target = "associationId")
    CotisationConfigDto toDto(CotisationConfigEntity entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "association", ignore = true)
    CotisationConfigEntity toEntity(CotisationConfigDto dto);

    // Updates only the modifiable fields of an existing entity — preserves id, association and audit dates
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "association", ignore = true)
    @Mapping(target = "dateCreation", ignore = true)

    void updateEntity(CotisationConfigDto dto, @MappingTarget CotisationConfigEntity entity);
}