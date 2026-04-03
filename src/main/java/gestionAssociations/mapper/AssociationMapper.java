package gestionAssociations.mapper;

import gestionAssociations.dto.AssociationDto;
import gestionAssociations.entity.AssociationEntity;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface AssociationMapper {

    // Entity → Dto (pour afficher)
    AssociationDto toDto(AssociationEntity entity);

    // CreateDto → Entity (pour créer)
    AssociationEntity toEntity(AssociationDto dto);
}
