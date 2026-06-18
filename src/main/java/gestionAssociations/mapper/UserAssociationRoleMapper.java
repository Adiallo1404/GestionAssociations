package gestionAssociations.mapper;

import gestionAssociations.dto.UserAssociationRoleDto;
import gestionAssociations.entity.UserAssociationRoleEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface UserAssociationRoleMapper {

    @Mapping(source = "user.id",         target = "userId")
    @Mapping(source = "association.id",   target = "associationId")
    @Mapping(source = "role.id",          target = "roleId")
    @Mapping(source = "role.name",        target = "roleName")
    @Mapping(source = "association.name", target = "associationName")
    UserAssociationRoleDto toDto(UserAssociationRoleEntity entity);

    @Mapping(target = "id",          ignore = true)
    @Mapping(target = "assignedAt",  ignore = true)
    @Mapping(target = "user",        ignore = true)
    @Mapping(target = "association", ignore = true)
    @Mapping(target = "role",        ignore = true)
    UserAssociationRoleEntity toEntity(UserAssociationRoleDto dto);
}