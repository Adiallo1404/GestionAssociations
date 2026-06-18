package gestionAssociations.mapper;

import gestionAssociations.dto.DepenseProjetDto;
import gestionAssociations.entity.DepenseProjetEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface DepenseProjetMapper {

    @Mapping(source = "projet.id",  target = "projetId")
    @Mapping(source = "projet.nom", target = "projetNom")
    DepenseProjetDto toDto(DepenseProjetEntity entity);

    @Mapping(target = "id",          ignore = true)
    @Mapping(target = "projet",      ignore = true)
    @Mapping(target = "dateCreation", ignore = true)
    DepenseProjetEntity toEntity(DepenseProjetDto dto);

    // Updates only the modifiable fields of an existing entity — preserves id, projet and dateCreation
    @Mapping(target = "id",          ignore = true)
    @Mapping(target = "projet",      ignore = true)
    @Mapping(target = "dateCreation", ignore = true)
    void updateEntity(DepenseProjetDto dto, @MappingTarget DepenseProjetEntity entity);
}