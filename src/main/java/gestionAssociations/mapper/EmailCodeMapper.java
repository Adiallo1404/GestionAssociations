package gestionAssociations.mapper;

import gestionAssociations.dto.EmailCodeDto;
import gestionAssociations.entity.EmailCodeEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface EmailCodeMapper {

    @Mapping(source = "user.id", target = "userId")
    EmailCodeDto toDto(EmailCodeEntity entity);

    @Mapping(target = "id",             ignore = true)
    @Mapping(target = "dateEnvoi",      ignore = true)
    @Mapping(target = "dateExpiration", ignore = true)
    @Mapping(target = "user",           ignore = true)
    EmailCodeEntity toEntity(EmailCodeDto dto);

    // Updates modifiable fields only.
    // id, dateEnvoi, dateExpiration, and user are preserved.
    @Mapping(target = "id",             ignore = true)
    @Mapping(target = "dateEnvoi",      ignore = true)
    @Mapping(target = "dateExpiration", ignore = true)
    @Mapping(target = "user",           ignore = true)
    void updateEntity(EmailCodeDto dto, @MappingTarget EmailCodeEntity entity);
}