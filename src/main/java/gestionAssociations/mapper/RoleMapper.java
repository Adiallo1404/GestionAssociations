package gestionAssociations.mapper;

import gestionAssociations.dto.RoleDto;
import gestionAssociations.entity.RoleEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.ArrayList;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface RoleMapper {

    // RoleEntity -> RoleDto
    default RoleDto toDto(RoleEntity entity) {
        if (entity == null) return null;

        return RoleDto.builder()
                .id(entity.getId())
                .name(entity.getName())
                .description(entity.getDescription())
                .externalReference(entity.getExternalReference())
                .permissions(entity.getPermissions() != null ? new ArrayList<>(entity.getPermissions()) : new ArrayList<>())
                .creationDate(entity.getCreationDate())
                .modificationDate(entity.getModificationDate())
                .build();
    }

    // RoleDto -> RoleEntity
    default RoleEntity toEntity(RoleDto dto) {
        if (dto == null) return null;

        return RoleEntity.builder()
                .id(dto.getId())
                .name(dto.getName())
                .description(dto.getDescription())
                .externalReference(dto.getExternalReference())
                .permissions(dto.getPermissions() != null ? new ArrayList<>(dto.getPermissions()) : new ArrayList<>())
                .build();
    }
}