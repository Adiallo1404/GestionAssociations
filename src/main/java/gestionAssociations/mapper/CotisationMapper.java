package gestionAssociations.mapper;

import gestionAssociations.dto.CotisationDto;
import gestionAssociations.entity.CotisationEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CotisationMapper {

    @Mapping(source = "association.id", target = "associationId")
    @Mapping(source = "member.id",      target = "memberId")
    CotisationDto toDto(CotisationEntity entity);

    @Mapping(target = "id",           ignore = true)
    @Mapping(target = "dateCreation", ignore = true)
    @Mapping(target = "association",  ignore = true)
    @Mapping(target = "member",       ignore = true)
    CotisationEntity toEntity(CotisationDto dto);

    // Updates modifiable fields only.
    // id, dateCreation, association, and member are preserved.
    @Mapping(target = "id",           ignore = true)
    @Mapping(target = "dateCreation", ignore = true)
    @Mapping(target = "association",  ignore = true)
    @Mapping(target = "member",       ignore = true)
    void updateEntity(CotisationDto dto, @MappingTarget CotisationEntity entity);
}