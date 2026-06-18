package gestionAssociations.mapper;

import gestionAssociations.dto.PartenaireProjetDto;
import gestionAssociations.entity.PartenaireProjetEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface PartenaireProjetMapper {

    @Mapping(source = "projet.id",  target = "projetId")
    @Mapping(source = "projet.nom", target = "projetNom")
    PartenaireProjetDto toDto(PartenaireProjetEntity entity);

    @Mapping(target = "id",           ignore = true)
    @Mapping(target = "projet",       ignore = true)
    @Mapping(target = "dateCreation", ignore = true)
    PartenaireProjetEntity toEntity(PartenaireProjetDto dto);

    // Updates only the modifiable fields — preserves id, projet and dateCreation
    @Mapping(target = "id",           ignore = true)
    @Mapping(target = "projet",       ignore = true)
    @Mapping(target = "dateCreation", ignore = true)
    void updateEntity(PartenaireProjetDto dto, @MappingTarget PartenaireProjetEntity entity);
}