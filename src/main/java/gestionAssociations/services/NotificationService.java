package gestionAssociations.services;

import gestionAssociations.dto.NotificationDto;
import gestionAssociations.entity.NotificationEntity;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface NotificationService {

    NotificationDto createNotification(@Valid NotificationDto notificationDto);

    NotificationDto getNotificationById(Long id);

    NotificationDto markAsRead(Long id);

    NotificationDto deleteNotification(Long id);

    Page<NotificationDto> getNotificationsByFilters(Long destinataireId, Long associationId, NotificationEntity.StatutNotification statut, NotificationEntity.TypeNotification typeNotification, Pageable pageable);
}
