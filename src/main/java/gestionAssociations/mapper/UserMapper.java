package gestionAssociations.mapper;

import gestionAssociations.dto.UserDto;
import gestionAssociations.entity.UserEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface UserMapper {

    UserDto toDto(UserEntity entity);

    @Mapping(target = "id",                   ignore = true)
    @Mapping(target = "keycloakId",           ignore = true)
    @Mapping(target = "dateCreation",         ignore = true)
    @Mapping(target = "lastModified",         ignore = true)
    @Mapping(target = "member",               ignore = true)
    @Mapping(target = "userAssociationRoles", ignore = true)
    UserEntity toEntity(UserDto dto);

    // Updates modifiable fields only.
    // keycloakId, globalRole, dates, and relations are preserved.
    @Mapping(target = "id",                   ignore = true)
    @Mapping(target = "keycloakId",           ignore = true)
    @Mapping(target = "globalRole",           ignore = true)
    @Mapping(target = "dateCreation",         ignore = true)
    @Mapping(target = "lastModified",         ignore = true)
    @Mapping(target = "member",               ignore = true)
    @Mapping(target = "userAssociationRoles", ignore = true)
    void updateEntity(UserDto dto, @MappingTarget UserEntity entity);
}