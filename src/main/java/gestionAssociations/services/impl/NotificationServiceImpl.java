package gestionAssociations.services.impl;

import gestionAssociations.dto.NotificationDto;
import gestionAssociations.entity.*;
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
    AssociationRepository associationRepository;
    UserRepository userRepository;
    MemberRepository memberRepository;
    NotificationMapper notificationMapper;
    SecurityUtils securityUtils;

    // CREATE

    @Override
    public NotificationDto createNotification(NotificationDto dto) {

        if (!securityUtils.isAdminOrSuperAdmin()) {
            throw new SecurityException("Accès refusé : seul un ADMIN peut créer une notification");
        }

        if (dto.getAssociationId() == null || dto.getDestinataireId() == null) {
            throw new IllegalArgumentException("AssociationId and DestinataireId are required");
        }

        if (!securityUtils.isSuperAdmin()) {
            checkAdminOwnsAssociation(dto.getAssociationId());
        }

        AssociationEntity association = getAssociationOrThrow(dto.getAssociationId());
        UserEntity destinataire = getUserOrThrow(dto.getDestinataireId());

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

    // READ ONE

    @Override
    @Transactional(readOnly = true)
    public NotificationDto getNotificationById(Long id) {

        NotificationEntity entity = getNotificationOrThrow(id);

        if (securityUtils.isUser()) {
            checkUserOwnsNotification(entity);
        } else if (!securityUtils.isSuperAdmin()) {
            checkAdminOwnsAssociation(entity.getAssociation().getId());
        }

        return notificationMapper.toDto(entity);
    }

    // MARK AS READ

    @Override
    public NotificationDto markAsRead(Long id) {

        NotificationEntity entity = getNotificationOrThrow(id);

        if (securityUtils.isUser()) {
            checkUserOwnsNotification(entity);
        } else if (!securityUtils.isSuperAdmin()) {
            checkAdminOwnsAssociation(entity.getAssociation().getId());
        }

        if (entity.getStatut() != NotificationEntity.StatutNotification.LUE) {
            entity.setStatut(NotificationEntity.StatutNotification.LUE);
            entity.setDateLecture(LocalDateTime.now());
        }

        return notificationMapper.toDto(notificationRepository.save(entity));
    }

    // DELETE
    @Override
    public NotificationDto deleteNotification(Long id) {

        NotificationEntity entity = getNotificationOrThrow(id);

        if (!securityUtils.isAdminOrSuperAdmin()) {
            throw new SecurityException("Accès refusé : seul un ADMIN peut supprimer une notification");
        }

        if (!securityUtils.isSuperAdmin()) {
            checkAdminOwnsAssociation(entity.getAssociation().getId());
        }

        if (entity.getTypeNotification() == NotificationEntity.TypeNotification.RAPPEL_ECHEANCE) {
            throw new ForbiddenActionException("Cannot delete urgent notification");
        }

        notificationRepository.delete(entity);

        return notificationMapper.toDto(entity);
    }

    // 🔔 POLLING SIMPLE (FIRST LOAD)

    @Override
    @Transactional(readOnly = true)
    public List<NotificationDto> getLatestUnreadNotifications() {

        Long userId = securityUtils.getCurrentUserId();

        List<NotificationEntity> notifications =
                notificationRepository.findLatestUnreadWithFilters(userId, null);

        return notifications.stream()
                .map(notificationMapper::toDto)
                .toList();
    }

    // 🔔 POLLING INTELLIGENT (NEW DATA ONLY)

    @Override
    @Transactional(readOnly = true)
    public List<NotificationDto> getLatestUnreadNotifications(LocalDateTime lastDate) {

        Long userId = securityUtils.getCurrentUserId();

        List<NotificationEntity> notifications =
                notificationRepository.findLatestUnreadWithFilters(userId, lastDate);

        return notifications.stream()
                .map(notificationMapper::toDto)
                .toList();
    }

    // FILTERS

    @Override
    @Transactional(readOnly = true)
    public Page<NotificationDto> getNotificationsByFilters(
            Long destinataireId,
            Long associationId,
            NotificationEntity.StatutNotification statut,
            NotificationEntity.TypeNotification typeNotification,
            Pageable pageable) {

        Long filteredDestinataireId = destinataireId;
        Long filteredAssociationId = associationId;
        Set<Long> filteredAssociationIds = null;

        if (!securityUtils.isSuperAdmin()) {

            if (securityUtils.isUser()) {
                filteredDestinataireId = securityUtils.getCurrentUserId();
            } else {
                UserEntity currentUser = securityUtils.getCurrentUser();

                if (filteredAssociationId != null) {
                    checkAdminOwnsAssociation(filteredAssociationId);
                } else {
                    filteredAssociationIds = currentUser.getUserAssociationRoles()
                            .stream()
                            .map(uar -> uar.getAssociation().getId())
                            .collect(Collectors.toSet());
                }
            }
        }

        return notificationRepository
                .findAllByFilters(
                        filteredDestinataireId,
                        filteredAssociationId,
                        filteredAssociationIds,
                        statut,
                        typeNotification,
                        pageable
                )
                .map(notificationMapper::toDto);
    }

    // HELPERS

    private void checkAdminOwnsAssociation(Long associationId) {
        UserEntity user = securityUtils.getCurrentUser();

        boolean owns = user.getUserAssociationRoles()
                .stream()
                .anyMatch(r -> r.getAssociation().getId().equals(associationId));

        if (!owns) {
            throw new SecurityException("Accès refusé : vous n'appartenez pas à cette association");
        }
    }

    private void checkUserOwnsNotification(NotificationEntity notification) {
        Long userId = securityUtils.getCurrentUserId();

        if (!notification.getDestinataire().getId().equals(userId)) {
            throw new SecurityException("Accès refusé : ce n'est pas votre notification");
        }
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