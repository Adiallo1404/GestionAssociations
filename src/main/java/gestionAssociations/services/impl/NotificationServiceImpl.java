package gestionAssociations.services.impl;

import gestionAssociations.dto.NotificationDto;
import gestionAssociations.entity.*;
import gestionAssociations.enums.StatutNotification;
import gestionAssociations.enums.TypeNotification;
import gestionAssociations.exception.ForbiddenActionException;
import gestionAssociations.exception.ResourceNotFoundException;
import gestionAssociations.mapper.NotificationMapper;
import gestionAssociations.repository.*;
import gestionAssociations.security.SecurityUtils;
import gestionAssociations.services.NotificationService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class NotificationServiceImpl implements NotificationService {

    static final String NOTIFICATION = "Notification";
    static final String ASSOCIATION  = "Association";
    static final String USER         = "User";
    static final String MEMBER       = "Member";

    NotificationRepository notificationRepository;
    AssociationRepository  associationRepository;
    UserRepository         userRepository;
    MemberRepository       memberRepository;
    NotificationMapper     notificationMapper;
    SecurityUtils          securityUtils;

    @Override
    public NotificationDto createNotification(NotificationDto dto) {

        if (!securityUtils.isAdminOrSuperAdmin()) {
            throw new AccessDeniedException("Access denied: only an admin can create a notification");
        }

        if (!securityUtils.isSuperAdmin()) {
            checkAdminOwnsAssociation(dto.getAssociationId());
        }

        AssociationEntity association  = getAssociationOrThrow(dto.getAssociationId());
        UserEntity        destinataire = getUserOrThrow(dto.getDestinataireId());

        NotificationEntity entity = notificationMapper.toEntity(dto);
        entity.setAssociation(association);
        entity.setDestinataire(destinataire);

        if (dto.getMemberId() != null) {
            entity.setMember(getMemberOrThrow(dto.getMemberId()));
        }

        NotificationEntity saved = notificationRepository.save(entity);
        log.info("createNotification ok - id: {}", saved.getId());
        return notificationMapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public NotificationDto getNotificationById(Long id) {

        NotificationEntity entity = getNotificationOrThrow(id);

        if (securityUtils.isUser()) {
            checkUserOwnsNotification(entity);
        } else if (!securityUtils.isSuperAdmin()) {
            checkAdminOwnsAssociation(entity.getAssociation().getId());
        }

        log.info("getNotificationById ok - id: {}", id);
        return notificationMapper.toDto(entity);
    }

    @Override
    public NotificationDto markAsRead(Long id) {

        NotificationEntity entity = getNotificationOrThrow(id);

        if (securityUtils.isUser()) {
            checkUserOwnsNotification(entity);
        } else if (!securityUtils.isSuperAdmin()) {
            checkAdminOwnsAssociation(entity.getAssociation().getId());
        }

        if (entity.getStatut() != StatutNotification.LUE) {
            entity.setStatut(StatutNotification.LUE);
            entity.setDateLecture(LocalDateTime.now());
        }

        NotificationEntity updated = notificationRepository.save(entity);
        log.info("markAsRead ok - id: {}", id);
        return notificationMapper.toDto(updated);
    }

    @Override
    public void deleteNotification(Long id) {

        NotificationEntity entity = getNotificationOrThrow(id);

        if (!securityUtils.isAdminOrSuperAdmin()) {
            throw new AccessDeniedException("Access denied: only an admin can delete a notification");
        }

        if (!securityUtils.isSuperAdmin()) {
            checkAdminOwnsAssociation(entity.getAssociation().getId());
        }

        if (entity.getTypeNotification() == TypeNotification.RAPPEL_ECHEANCE) {
            throw new ForbiddenActionException("Cannot delete an urgent notification");
        }

        notificationRepository.delete(entity);
        log.info("deleteNotification ok - id: {}", id);
    }

    // Returns the latest unread notifications for the current user.
    // When lastDate is null, returns the latest 10 regardless of date (initial load).
    // When lastDate is provided, returns only notifications created after that date (incremental polling).
    @Override
    @Transactional(readOnly = true)
    public List<NotificationDto> getLatestUnreadNotifications(LocalDateTime lastDate) {

        Long userId = securityUtils.getCurrentUserId();

        List<NotificationEntity> notifications =
                notificationRepository.findLatestUnreadWithFilters(userId, lastDate);

        log.info("getLatestUnreadNotifications ok - userId: {}, count: {}", userId, notifications.size());

        return notifications.stream()
                .map(notificationMapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<NotificationDto> getNotificationsByFilters(
            Long destinataireId,
            Long associationId,
            StatutNotification statut,
            TypeNotification typeNotification,
            Pageable pageable) {

        Long filteredDestinataireId = destinataireId;
        Long filteredAssociationId  = associationId;
        Set<Long> filteredAssociationIds = null;

        if (!securityUtils.isSuperAdmin()) {
            if (securityUtils.isUser()) {
                // Users can only see their own notifications
                filteredDestinataireId = securityUtils.getCurrentUserId();
            } else if (filteredAssociationId != null) {
                checkAdminOwnsAssociation(filteredAssociationId);
            } else {
                // Admins are scoped to all their associations
                filteredAssociationIds = securityUtils.getCurrentUser().getUserAssociationRoles().stream()
                        .map(uar -> uar.getAssociation().getId())
                        .collect(Collectors.toSet());
            }
        }

        Page<NotificationDto> page = notificationRepository
                .findAllByFilters(filteredDestinataireId, filteredAssociationId, filteredAssociationIds,
                        statut, typeNotification, pageable)
                .map(notificationMapper::toDto);

        log.info("getNotificationsByFilters ok - total: {}", page.getTotalElements());
        return page;
    }

    // Private helpers

    private void checkAdminOwnsAssociation(Long associationId) {
        if (!belongsToAssociation(associationId)) {
            throw new AccessDeniedException("Access denied: you do not belong to this association");
        }
    }

    private void checkUserOwnsNotification(NotificationEntity notification) {
        Long userId = securityUtils.getCurrentUserId();
        if (!notification.getDestinataire().getId().equals(userId)) {
            throw new AccessDeniedException("Access denied: this notification does not belong to you");
        }
    }

    private boolean belongsToAssociation(Long associationId) {
        return securityUtils.getCurrentUser().getUserAssociationRoles().stream()
                .anyMatch(r -> r.getAssociation().getId().equals(associationId));
    }

    private NotificationEntity getNotificationOrThrow(Long id) {
        return notificationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(NOTIFICATION, id));
    }

    private AssociationEntity getAssociationOrThrow(Long id) {
        return associationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ASSOCIATION, id));
    }

    private UserEntity getUserOrThrow(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(USER, id));
    }

    private MemberEntity getMemberOrThrow(Long id) {
        return memberRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(MEMBER, id));
    }
}