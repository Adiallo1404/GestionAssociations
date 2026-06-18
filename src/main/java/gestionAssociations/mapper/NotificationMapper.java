package gestionAssociations.mapper;

import gestionAssociations.dto.NotificationDto;
import gestionAssociations.entity.NotificationEntity;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface NotificationMapper {

    @Mapping(source = "association.id",   target = "associationId")
    @Mapping(source = "destinataire.id",  target = "destinataireId")
    @Mapping(source = "member.id",        target = "memberId")
    NotificationDto toDto(NotificationEntity entity);

    @Mapping(target = "id",              ignore = true)
    @Mapping(target = "statut",          ignore = true)
    @Mapping(target = "dateCreation",    ignore = true)
    @Mapping(target = "dateLecture",     ignore = true)
    @Mapping(target = "envoyeeParEmail", ignore = true)
    @Mapping(target = "association",     ignore = true)
    @Mapping(target = "destinataire",    ignore = true)
    @Mapping(target = "member",          ignore = true)
    NotificationEntity toEntity(NotificationDto dto);

    // Applies non-null fields from dto onto an existing entity (used for partial updates)
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id",              ignore = true)
    @Mapping(target = "statut",          ignore = true)
    @Mapping(target = "dateCreation",    ignore = true)
    @Mapping(target = "dateLecture",     ignore = true)
    @Mapping(target = "envoyeeParEmail", ignore = true)
    @Mapping(target = "association",     ignore = true)
    @Mapping(target = "destinataire",    ignore = true)
    @Mapping(target = "member",          ignore = true)
    void updateEntity(NotificationDto dto, @MappingTarget NotificationEntity entity);
}