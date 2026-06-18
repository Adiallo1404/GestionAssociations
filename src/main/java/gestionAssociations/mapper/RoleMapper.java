package gestionAssociations.mapper;

import gestionAssociations.dto.RoleDto;
import gestionAssociations.entity.RoleEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface RoleMapper {

    RoleDto toDto(RoleEntity entity);

    @Mapping(target = "id",                   ignore = true)
    @Mapping(target = "creationDate",         ignore = true)
    @Mapping(target = "modificationDate",     ignore = true)
    @Mapping(target = "userAssociationRoles", ignore = true)
    RoleEntity toEntity(RoleDto dto);

    // Updates only the modifiable fields — preserves id, dates and role assignments
    @Mapping(target = "id",                   ignore = true)
    @Mapping(target = "creationDate",         ignore = true)
    @Mapping(target = "modificationDate",     ignore = true)
    @Mapping(target = "userAssociationRoles", ignore = true)
    void updateEntity(RoleDto dto, @MappingTarget RoleEntity entity);
}