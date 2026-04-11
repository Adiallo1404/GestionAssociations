package gestionAssociations.services.impl;

import gestionAssociations.dto.EmailEnvoyeDto;
import gestionAssociations.entity.AssociationEntity;
import gestionAssociations.entity.EmailEnvoyeEntity;
import gestionAssociations.dto.filter.EmailEnvoyeFilter;
import gestionAssociations.exception.ResourceNotFoundException;
import gestionAssociations.mapper.EmailEnvoyeMapper;
import gestionAssociations.repository.AssociationRepository;
import gestionAssociations.repository.EmailEnvoyeRepository;
import gestionAssociations.services.EmailEnvoyeService;
import lombok.AccessLevel;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EmailEnvoyeServiceImpl implements EmailEnvoyeService {

    static final String EMAIL = "EmailEnvoye";
    static final String ASSOCIATION = "Association";

    final EmailEnvoyeRepository emailEnvoyeRepository;
    final AssociationRepository associationRepository;
    final EmailEnvoyeMapper emailEnvoyeMapper;

    /** Envoi / Création d'un email */
    @Override
    public EmailEnvoyeDto sendEmail(EmailEnvoyeDto dto) {

        // Rattachement de l'association si fournie
        AssociationEntity association = null;
        if (dto.getAssociationId() != null) {
            association = getAssociationOrThrow(dto.getAssociationId());
        }

        // Mapping DTO -> Entity
        EmailEnvoyeEntity entity = emailEnvoyeMapper.toEntity(dto);
        entity.setAssociation(association);
        entity.setDateEnvoi(LocalDateTime.now());

        // Sauvegarde en base
        EmailEnvoyeEntity saved = emailEnvoyeRepository.save(entity);

        log.info("sendEmail ok - id: {}, destinataire: {}", saved.getId(), saved.getDestinataire());

        return emailEnvoyeMapper.toDto(saved);
    }

    /** Récupération par ID */
    @Override
    @Transactional(readOnly = true)
    public EmailEnvoyeDto getEmailById(Long id) {
        EmailEnvoyeEntity entity = getEmailOrThrow(id);
        log.info("getEmailById ok - id: {}", id);
        return emailEnvoyeMapper.toDto(entity);
    }

    /** Suppression d'un email */
    @Override
    public EmailEnvoyeDto deleteEmail(Long id) {
        EmailEnvoyeEntity entity = getEmailOrThrow(id);
        EmailEnvoyeDto deletedDto = emailEnvoyeMapper.toDto(entity);
        emailEnvoyeRepository.delete(entity);
        log.info("deleteEmail ok - id: {}", id);
        return deletedDto;
    }

    /** Recherche paginée avec filtres  */
    @Override
    @Transactional(readOnly = true)
    public Page<EmailEnvoyeDto> getEmailsByFilters(String destinataire, String sujet, Long associationId, Pageable pageable) {
        EmailEnvoyeFilter filter = EmailEnvoyeFilter.builder()
                .destinataire(destinataire)
                .sujet(sujet)
                .associationId(associationId)
                .build();

        Page<EmailEnvoyeDto> dtos = emailEnvoyeRepository
                .findAllByFilters(filter, pageable)
                .map(emailEnvoyeMapper::toDto);

        log.info("getEmailsByFilters ok - destinataire: {}, sujet: {}, total: {}",
                destinataire, sujet, dtos.getTotalElements());

        return dtos;
    }

    /** Helpers privés */

    private EmailEnvoyeEntity getEmailOrThrow(Long id) {
        return emailEnvoyeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(EMAIL, id));
    }

    private AssociationEntity getAssociationOrThrow(Long id) {
        return associationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ASSOCIATION, id));
    }
}
