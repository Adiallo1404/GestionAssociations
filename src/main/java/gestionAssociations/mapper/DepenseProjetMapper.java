package gestionAssociations.mapper;

import gestionAssociations.dto.DepenseProjetDto;
import gestionAssociations.entity.DepenseProjetEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface DepenseProjetMapper {

    @Mapping(source = "projet.id",  target = "projetId")
    @Mapping(source = "projet.nom", target = "projetNom")
    DepenseProjetDto toDto(DepenseProjetEntity entity);

    @Mapping(target = "projet", ignore = true)
    DepenseProjetEntity toEntity(DepenseProjetDto dto);
}