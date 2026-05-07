package gestionAssociations.mapper;

import gestionAssociations.dto.NotificationDto;
import gestionAssociations.entity.NotificationEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface NotificationMapper {

    @Mapping(source = "association.id", target = "associationId")
    @Mapping(source = "destinataire.id", target = "destinataireId")
    @Mapping(source = "dateCreation", target = "dateCreation")
    @Mapping(source = "member.id", target = "memberId")
    NotificationDto toDto(NotificationEntity entity);

    @Mapping(target = "association", ignore = true)
    @Mapping(target = "destinataire", ignore = true)
    @Mapping(target = "member", ignore = true)
    NotificationEntity toEntity(NotificationDto dto);
}