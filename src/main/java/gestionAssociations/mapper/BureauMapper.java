package gestionAssociations.mapper;

import gestionAssociations.dto.BureauDto;
import gestionAssociations.entity.BureauEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface BureauMapper {

    @Mapping(source = "association.id",   target = "associationId")
    @Mapping(source = "association.name", target = "associationName")
    @Mapping(source = "member.id",        target = "memberId")
    @Mapping(source = "member.firstName", target = "membrePrenom")
    @Mapping(source = "member.lastName",  target = "membreNom")
    @Mapping(source = "member.email",     target = "membreEmail")
    BureauDto toDto(BureauEntity entity);

    @Mapping(target = "id",           ignore = true)
    @Mapping(target = "dateCreation", ignore = true)
    @Mapping(target = "association",  ignore = true)
    @Mapping(target = "member",       ignore = true)
    BureauEntity toEntity(BureauDto dto);

    // Updates modifiable fields only.
    // id, dateCreation, association, and member are preserved.
    @Mapping(target = "id",           ignore = true)
    @Mapping(target = "dateCreation", ignore = true)
    @Mapping(target = "association",  ignore = true)
    @Mapping(target = "member",       ignore = true)
    void updateEntity(BureauDto dto, @MappingTarget BureauEntity entity);
}