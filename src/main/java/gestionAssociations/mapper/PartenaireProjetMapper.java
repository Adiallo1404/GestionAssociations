package gestionAssociations.mapper;

import gestionAssociations.dto.PartenaireProjetDto;
import gestionAssociations.entity.PartenaireProjetEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface PartenaireProjetMapper {

    @Mapping(source = "projet.id",  target = "projetId")
    @Mapping(source = "projet.nom", target = "projetNom")
    PartenaireProjetDto toDto(PartenaireProjetEntity entity);

    @Mapping(target = "projet", ignore = true)
    PartenaireProjetEntity toEntity(PartenaireProjetDto dto);
}