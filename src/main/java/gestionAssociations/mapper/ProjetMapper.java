package gestionAssociations.mapper;

import gestionAssociations.dto.ProjetDto;
import gestionAssociations.entity.ProjetEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ProjetMapper {

    @Mapping(source = "association.id",         target = "associationId")
    @Mapping(source = "association.name",       target = "associationName")
    @Mapping(source = "chefDeProjet.id",        target = "chefDeProjetId")
    @Mapping(source = "chefDeProjet.firstName", target = "chefDeProjetPrenom")
    @Mapping(source = "chefDeProjet.lastName",  target = "chefDeProjetNom")
    @Mapping(source = "chefDeProjet.email",     target = "chefDeProjetEmail")
    @Mapping(target = "totalDepenses",          ignore = true)
    @Mapping(target = "depenses",               ignore = true)
    @Mapping(target = "partenaires",            ignore = true)
    ProjetDto toDto(ProjetEntity entity);

    @Mapping(target = "id",           ignore = true)
    @Mapping(target = "dateCreation", ignore = true)
    @Mapping(target = "association",  ignore = true)
    @Mapping(target = "chefDeProjet", ignore = true)
    @Mapping(target = "depenses",     ignore = true)
    @Mapping(target = "partenaires",  ignore = true)
    ProjetEntity toEntity(ProjetDto dto);

    // Updates only the modifiable fields — preserves id, dateCreation and all relations
    @Mapping(target = "id",           ignore = true)
    @Mapping(target = "dateCreation", ignore = true)
    @Mapping(target = "association",  ignore = true)
    @Mapping(target = "chefDeProjet", ignore = true)
    @Mapping(target = "depenses",     ignore = true)
    @Mapping(target = "partenaires",  ignore = true)
    void updateEntity(ProjetDto dto, @MappingTarget ProjetEntity entity);
}