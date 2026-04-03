package gestionAssociations.mapper;

import gestionAssociations.dto.MemberDto;
import gestionAssociations.entity.MemberEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface MemberMapper {

    @Mapping(source = "association.id", target = "associationId")
    MemberDto toDto(MemberEntity entity);

    @Mapping(target = "association", ignore = true)
    MemberEntity toEntity(MemberDto dto);
}