package gestionAssociations.mapper;

import gestionAssociations.dto.EmailCodeDto;
import gestionAssociations.entity.EmailCodeEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface EmailCodeMapper {

    @Mapping(source = "user.id", target = "userId")
    EmailCodeDto toDto(EmailCodeEntity entity);

    @Mapping(target = "user", ignore = true)
    EmailCodeEntity toEntity(EmailCodeDto dto);
}