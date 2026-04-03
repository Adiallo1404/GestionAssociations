package gestionAssociations.mapper;

import gestionAssociations.dto.LienPartageDto;
import gestionAssociations.entity.LienPartageEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface LienPartageMapper {

    @Mapping(source = "document.id", target = "documentId")
    @Mapping(source = "creePar.id", target = "creeParId")
    LienPartageDto toDto(LienPartageEntity entity);

    @Mapping(target = "document", ignore = true)
    @Mapping(target = "creePar", ignore = true)
    LienPartageEntity toEntity(LienPartageDto dto);
}