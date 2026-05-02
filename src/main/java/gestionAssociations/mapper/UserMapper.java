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

    UserDto toDto(UserEntity entity);

    @Mapping(target = "userAssociationRoles", ignore = true)
    @Mapping(target = "dateCreation", ignore = true)
    @Mapping(target = "password", ignore = true)
    UserEntity toEntity(UserDto dto);
}
