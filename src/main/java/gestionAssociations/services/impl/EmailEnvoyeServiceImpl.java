package gestionAssociations.services.impl;

import gestionAssociations.dto.EmailEnvoyeDto;
import gestionAssociations.dto.filter.EmailEnvoyeFilter;
import gestionAssociations.entity.AssociationEntity;
import gestionAssociations.entity.EmailEnvoyeEntity;
import gestionAssociations.entity.UserEntity;
import gestionAssociations.exception.ResourceNotFoundException;
import gestionAssociations.mapper.EmailEnvoyeMapper;
import gestionAssociations.repository.AssociationRepository;
import gestionAssociations.repository.EmailEnvoyeRepository;
import gestionAssociations.security.SecurityUtils;
import gestionAssociations.services.EmailEnvoyeService;
import gestionAssociations.utils.ValidationUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EmailEnvoyeServiceImpl implements EmailEnvoyeService {

    static final String EMAIL       = "EmailEnvoye";
    static final String ASSOCIATION = "Association";
    static final String SUCCES      = "SUCCES";
    static final String ECHEC       = "ECHEC";

    EmailEnvoyeRepository emailEnvoyeRepository;
    AssociationRepository associationRepository;
    EmailEnvoyeMapper     emailEnvoyeMapper;
    SecurityUtils         securityUtils;
    JavaMailSender        mailSender;

    @NonFinal
    @Value("${app.mail.destinataire-contact}")
    String destinataireContact; // alassanediallozig@gmail.com dans application.properties

    // -------------------------------------------------------------------------
    // 🔵 Envoi depuis le back-office (avec association)
    // -------------------------------------------------------------------------
    @Override
    public EmailEnvoyeDto sendEmail(EmailEnvoyeDto dto) {

        ValidationUtils.validateEmail(dto.getDestinataire());

        if (!securityUtils.isSuperAdmin() && dto.getAssociationId() != null) {
            checkAdminOwnsAssociation(dto.getAssociationId());
        }

        AssociationEntity association = null;
        if (dto.getAssociationId() != null) {
            association = getAssociationOrThrow(dto.getAssociationId());
        }

        EmailEnvoyeEntity entity = emailEnvoyeMapper.toEntity(dto);
        entity.setAssociation(association);
        entity.setDateEnvoi(LocalDateTime.now());

        // ✅ Tentative d'envoi email réel
        String statut = envoyerEmailReel(dto.getDestinataire(), dto.getSujet(), dto.getContenu());
        entity.setStatutEnvoi(statut);

        EmailEnvoyeEntity saved = emailEnvoyeRepository.save(entity);
        log.info("sendEmail ok - id: {}, destinataire: {}, statut: {}", saved.getId(), saved.getDestinataire(), statut);
        return emailEnvoyeMapper.toDto(saved);
    }

    // -------------------------------------------------------------------------
    // 🟢 Envoi depuis le formulaire de contact public (sans association)
    // -------------------------------------------------------------------------
    @Override
    public EmailEnvoyeDto sendContactEmail(EmailEnvoyeDto dto) {

        ValidationUtils.validateEmail(dto.getDestinataire());

        // Le destinataire est toujours ton adresse fixe
        String sujetFormate = "[Contact Site] " + dto.getSujet();
        String contenuFormate = "Message de : " + dto.getNomExpediteur()
                + " <" + dto.getDestinataire() + ">\n\n"
                + dto.getContenu();

        // ✅ Tentative d'envoi email réel vers ton adresse
        String statut = envoyerEmailReel(destinataireContact, sujetFormate, contenuFormate);

        // ✅ Sauvegarde en base avec statut
        EmailEnvoyeEntity entity = EmailEnvoyeEntity.builder()
                .nomExpediteur(dto.getNomExpediteur())
                .destinataire(destinataireContact)
                .sujet(sujetFormate)
                .contenu(contenuFormate)
                .statutEnvoi(statut)
                .association(null)
                .build();

        EmailEnvoyeEntity saved = emailEnvoyeRepository.save(entity);
        log.info("sendContactEmail ok - id: {}, expediteur: {}, statut: {}", saved.getId(), saved.getNomExpediteur(), statut);
        return emailEnvoyeMapper.toDto(saved);
    }

    // -------------------------------------------------------------------------
    // 📋 Lecture
    // -------------------------------------------------------------------------
    @Override
    @Transactional(readOnly = true)
    public EmailEnvoyeDto getEmailById(Long id) {

        EmailEnvoyeEntity entity = getEmailOrThrow(id);

        if (!securityUtils.isSuperAdmin() && entity.getAssociation() != null) {
            checkAdminOwnsAssociation(entity.getAssociation().getId());
        }

        log.info("getEmailById ok - id: {}", id);
        return emailEnvoyeMapper.toDto(entity);
    }

    @Override
    public EmailEnvoyeDto deleteEmail(Long id) {

        EmailEnvoyeEntity entity = getEmailOrThrow(id);

        if (!securityUtils.isSuperAdmin() && entity.getAssociation() != null) {
            checkAdminOwnsAssociation(entity.getAssociation().getId());
        }

        EmailEnvoyeDto deletedDto = emailEnvoyeMapper.toDto(entity);
        emailEnvoyeRepository.delete(entity);
        log.info("deleteEmail ok - id: {}", id);
        return deletedDto;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EmailEnvoyeDto> getEmailsByFilters(String nomExpediteur, String destinataire,
                                                   String sujet, String statutEnvoi,
                                                   Long associationId, Pageable pageable) {
        Long filteredAssociationId = associationId;

        if (!securityUtils.isSuperAdmin()) {
            UserEntity currentUser = securityUtils.getCurrentUser();
            Set<Long> associationIds = currentUser.getUserAssociationRoles().stream()
                    .map(uar -> uar.getAssociation().getId())
                    .collect(Collectors.toSet());

            if (filteredAssociationId != null) {
                if (!associationIds.contains(filteredAssociationId)) {
                    throw new SecurityException("Accès refusé : vous n'appartenez pas à cette association");
                }
            } else {
                filteredAssociationId = associationIds.stream().findFirst().orElse(null);
            }
        }

        EmailEnvoyeFilter filter = EmailEnvoyeFilter.builder()
                .nomExpediteur(nomExpediteur)
                .destinataire(destinataire)
                .sujet(sujet)
                .statutEnvoi(statutEnvoi)
                .associationId(filteredAssociationId)
                .build();

        Page<EmailEnvoyeDto> dtos = emailEnvoyeRepository
                .findAllByFilters(filter, pageable)
                .map(emailEnvoyeMapper::toDto);

        log.info("getEmailsByFilters ok - total: {}", dtos.getTotalElements());
        return dtos;
    }

    // -------------------------------------------------------------------------
    // Helpers privés
    // -------------------------------------------------------------------------

    /**
     * Tente l'envoi d'un email réel via JavaMailSender.
     * Retourne "SUCCES" ou "ECHEC" sans jamais lever d'exception.
     */
    private String envoyerEmailReel(String destinataire, String sujet, String contenu) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(destinataire);
            message.setSubject(sujet);
            message.setText(contenu);
            mailSender.send(message);
            return SUCCES;
        } catch (MailException e) {
            log.error("Échec envoi email vers {} : {}", destinataire, e.getMessage());
            return ECHEC;
        }
    }

    private void checkAdminOwnsAssociation(Long associationId) {
        UserEntity currentUser = securityUtils.getCurrentUser();
        boolean owns = currentUser.getUserAssociationRoles().stream()
                .anyMatch(uar -> uar.getAssociation().getId().equals(associationId));
        if (!owns) {
            throw new SecurityException("Accès refusé : vous n'appartenez pas à cette association");
        }
    }

    private EmailEnvoyeEntity getEmailOrThrow(Long id) {
        return emailEnvoyeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(EMAIL, id));
    }

    private AssociationEntity getAssociationOrThrow(Long id) {
        return associationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ASSOCIATION, id));
    }
}