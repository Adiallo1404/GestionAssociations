package gestionAssociations.services.impl;

import gestionAssociations.dto.NotificationDto;
import gestionAssociations.entity.AssociationEntity;
import gestionAssociations.entity.MemberEntity;
import gestionAssociations.entity.NotificationEntity;
import gestionAssociations.entity.UserEntity;
import gestionAssociations.exception.ForbiddenActionException;
import gestionAssociations.exception.ResourceNotFoundException;
import gestionAssociations.mapper.NotificationMapper;
import gestionAssociations.repository.AssociationRepository;
import gestionAssociations.repository.MemberRepository;
import gestionAssociations.repository.NotificationRepository;
import gestionAssociations.repository.UserRepository;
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

    /* Création d'une notification avec résolution des entités liées */
    @Override
    public NotificationDto createNotification(NotificationDto dto) {

        /* Résolution des entités obligatoires */
        if (dto.getAssociationId() == null || dto.getDestinataireId() == null) {
            throw new IllegalArgumentException("AssociationId and DestinataireId are required");
        }
        AssociationEntity association = getAssociationOrThrow(dto.getAssociationId());
        UserEntity destinataire = getUserOrThrow(dto.getDestinataireId());

        /* Mapping et rattachement des entités */
        NotificationEntity entity = notificationMapper.toEntity(dto);
        entity.setAssociation(association);
        entity.setDestinataire(destinataire);

        /* Rattachement optionnel du membre concerné */
        if (dto.getMemberId() != null) {
            MemberEntity member = getMemberOrThrow(dto.getMemberId());
            entity.setMember(member);
        }

        if (dto.getMemberId() != null) {
            MemberEntity member = getMemberOrThrow(dto.getMemberId());
            entity.setMember(member);
        }

        NotificationEntity saved = notificationRepository.save(entity);

        log.info("createNotification ok - id: {}, destinataireId: {}, associationId: {}",
                saved.getId(), destinataire.getId(), association.getId());

        return notificationMapper.toDto(saved);

    }

    /* Récupération d'une notification par son identifiant */
    @Override
    @Transactional(readOnly = true)
    public NotificationDto getNotificationById(Long id) {

        NotificationDto dto = notificationMapper.toDto(getNotificationOrThrow(id));

        log.info("getNotificationById ok - id: {}", id);

        return dto;
    }

    /* Marquage d'une notification comme lue avec horodatage */
    @Override
    public NotificationDto markAsRead(Long id) {

        NotificationEntity entity = getNotificationOrThrow(id);

        if (entity.getStatut() != NotificationEntity.StatutNotification.LUE) {
            entity.setStatut(NotificationEntity.StatutNotification.LUE);
            entity.setDateLecture(LocalDateTime.now());
        }

        /* Mise à jour du statut et de la date de lecture */
        entity.setStatut(NotificationEntity.StatutNotification.LUE);
        entity.setDateLecture(LocalDateTime.now());

        NotificationEntity updated = notificationRepository.save(entity);

        log.info("markAsRead ok - id: {}, dateLecture: {}", updated.getId(), updated.getDateLecture());

        return notificationMapper.toDto(updated);
    }

    /* Suppression d'une notification après récupération pour retour */
    @Override
    public NotificationDto deleteNotification(Long id) {

        NotificationEntity entity = getNotificationOrThrow(id);
        NotificationDto deletedDto = notificationMapper.toDto(entity);

        if (entity.getTypeNotification() == NotificationEntity.TypeNotification.RAPPEL_ECHEANCE) {
            throw new ForbiddenActionException("Cannot delete urgent notification");
        }

        notificationRepository.delete(entity);

        log.info("deleteNotification ok - id: {}", id);

        return deletedDto;
    }

    /* Recherche paginée avec filtres dynamiques QueryDSL */
    @Override
    @Transactional(readOnly = true)
    public Page<NotificationDto> getNotificationsByFilters(Long destinataireId, Long associationId,
                                                           NotificationEntity.StatutNotification statut,
                                                           NotificationEntity.TypeNotification typeNotification,
                                                           Pageable pageable) {

        Page<NotificationDto> dtos = notificationRepository
                .findAllByFilters(destinataireId, associationId, statut, typeNotification, pageable)
                .map(notificationMapper::toDto);

        log.info("getNotificationsByFilters ok - destinataireId: {}, associationId: {}, statut: {}, type: {}, total: {}",
                destinataireId, associationId, statut, typeNotification, dtos.getTotalElements());

        return dtos;
    }

    /* ───────────── helpers privés ───────────── */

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