package gestionAssociations.mapper;

import gestionAssociations.dto.DocumentDto;
import gestionAssociations.entity.DocumentEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface DocumentMapper {

    @Mapping(source = "association.id",   target = "associationId")
    @Mapping(source = "association.name", target = "associationName")
    @Mapping(source = "uploadePar.id",    target = "uploadeParId")
    @Mapping(source = "member.id",        target = "memberId")
    DocumentDto toDto(DocumentEntity entity);

    @Mapping(target = "id",            ignore = true)
    @Mapping(target = "dateUpload",    ignore = true)
    @Mapping(target = "urlStockage",   ignore = true)
    @Mapping(target = "cheminFichier", ignore = true)
    @Mapping(target = "association",   ignore = true)
    @Mapping(target = "uploadePar",    ignore = true)
    @Mapping(target = "member",        ignore = true)
    DocumentEntity toEntity(DocumentDto dto);

    // Updates modifiable fields only.
    // id, dateUpload, association, uploadePar, and member are preserved.
    // urlStockage, cheminFichier, lienPartage, and nombreTelechargements are managed by the server.
    @Mapping(target = "id",                    ignore = true)
    @Mapping(target = "dateUpload",            ignore = true)
    @Mapping(target = "urlStockage",           ignore = true)
    @Mapping(target = "cheminFichier",         ignore = true)
    @Mapping(target = "lienPartage",           ignore = true)
    @Mapping(target = "nombreTelechargements", ignore = true)
    @Mapping(target = "association",           ignore = true)
    @Mapping(target = "uploadePar",            ignore = true)
    @Mapping(target = "member",                ignore = true)
    void updateEntity(DocumentDto dto, @MappingTarget DocumentEntity entity);
}