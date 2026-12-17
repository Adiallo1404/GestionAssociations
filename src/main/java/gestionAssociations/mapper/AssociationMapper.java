package gestionAssociations.mapper;

import gestionAssociations.dto.AssociationDto;
import gestionAssociations.entity.AssociationEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface AssociationMapper {

    AssociationDto toDto(AssociationEntity entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "dateCreation", ignore = true)
    @Mapping(target = "parentAssociationId", ignore = true)
    AssociationEntity toEntity(AssociationDto dto);

    // Preserve identity, financial configuration and relationships.
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "dateCreation", ignore = true)
    @Mapping(target = "parentAssociationId", ignore = true)
    @Mapping(target = "referenceCurrency", ignore = true)
    @Mapping(target = "userAssociationRoles", ignore = true)
    @Mapping(target = "members", ignore = true)
    @Mapping(target = "memberHistories", ignore = true)
    @Mapping(target = "cotisations", ignore = true)
    @Mapping(target = "documents", ignore = true)
    @Mapping(target = "cotisationConfig", ignore = true)
    @Mapping(target = "notifications", ignore = true)
    @Mapping(target = "emailsEnvoyes", ignore = true)
    @Mapping(target = "bureaux", ignore = true)
    @Mapping(target = "projets", ignore = true)
    void updateEntity(
            AssociationDto dto,
            @MappingTarget AssociationEntity entity
    );
}