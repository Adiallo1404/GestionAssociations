package gestionAssociations.mapper;

import gestionAssociations.dto.RoleDto;
import gestionAssociations.dto.UserDto;
import gestionAssociations.entity.RoleEntity;
import gestionAssociations.entity.UserEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "associationId", expression = "java(getFirstAssociationId(entity))")
    UserDto toDto(UserEntity entity);

    @Mapping(target = "userAssociationRoles", ignore = true)
    @Mapping(target = "dateCreation", ignore = true)
    @Mapping(target = "password", ignore = true)
    UserEntity toEntity(UserDto dto);

    default Long getFirstAssociationId(UserEntity entity) {
        if (entity.getUserAssociationRoles() == null || entity.getUserAssociationRoles().isEmpty()) {
            return null;
        }
        return entity.getUserAssociationRoles().stream()
                .findFirst()
                .map(r -> r.getAssociation().getId())
                .orElse(null);
    }
}
