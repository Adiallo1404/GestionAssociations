package gestionAssociations.mapper;

import gestionAssociations.dto.CotisationDto;
import gestionAssociations.entity.CotisationEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CotisationMapper {

    @Mapping(source = "association.id", target = "associationId")
    @Mapping(source = "member.id", target = "memberId")
    @Mapping(source = "devise",         target = "devise")
    CotisationDto toDto(CotisationEntity entity);

    @Mapping(target = "association", ignore = true)
    @Mapping(target = "member", ignore = true)
    CotisationEntity toEntity(CotisationDto dto);
}