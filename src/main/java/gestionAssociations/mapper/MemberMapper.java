package gestionAssociations.mapper;

import gestionAssociations.dto.MemberDto;
import gestionAssociations.entity.MemberEntity;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface MemberMapper {

    @Mapping(source = "association.id",   target = "associationId")
    @Mapping(source = "association.name", target = "associationName")
    MemberDto toDto(MemberEntity entity);

    @Mapping(target = "id",          ignore = true)
    @Mapping(target = "association", ignore = true)
    @Mapping(target = "createdAt",   ignore = true)
    MemberEntity toEntity(MemberDto dto);

    // Applies non-null fields from dto onto an existing entity (used for partial updates)
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id",          ignore = true)
    @Mapping(target = "association", ignore = true)
    @Mapping(target = "createdAt",   ignore = true)
    void updateEntity(MemberDto dto, @MappingTarget MemberEntity entity);
}