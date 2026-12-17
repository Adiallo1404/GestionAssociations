package gestionAssociations.mapper;

import gestionAssociations.dto.PaiementDto;
import gestionAssociations.entity.PaiementEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.ERROR
)
public interface PaiementMapper {

    @Mapping(
            source = "association.id",
            target = "associationId"
    )
    @Mapping(
            source = "cotisation.id",
            target = "cotisationId"
    )
    PaiementDto toDto(PaiementEntity entity);
}