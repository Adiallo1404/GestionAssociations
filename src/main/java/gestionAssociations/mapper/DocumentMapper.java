package gestionAssociations.mapper;

import gestionAssociations.dto.DocumentDto;
import gestionAssociations.entity.DocumentEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface DocumentMapper {

    @Mapping(source = "association.id", target = "associationId")
    @Mapping(source = "association.name", target = "associationName")
    @Mapping(source = "uploadePar.id", target = "uploadeParId")
    @Mapping(source = "member.id", target = "memberId")
    DocumentDto toDto(DocumentEntity entity);

    @Mapping(target = "association", ignore = true)
    @Mapping(target = "uploadePar", ignore = true)
    @Mapping(target = "member", ignore = true)
    @Mapping(target = "dateUpload", ignore = true)
    DocumentEntity toEntity(DocumentDto dto);
}
