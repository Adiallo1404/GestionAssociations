package gestionAssociations.mapper;

import gestionAssociations.dto.CotisationConfigDto;
import gestionAssociations.entity.CotisationConfigEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CotisationConfigMapper {

    @Mapping(source = "association.id", target = "associationId")
    CotisationConfigDto toDto(CotisationConfigEntity entity);

    @Mapping(target = "association", ignore = true)
    CotisationConfigEntity toEntity(CotisationConfigDto dto);
}