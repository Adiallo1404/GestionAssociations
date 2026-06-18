package gestionAssociations.services.impl;

import gestionAssociations.dto.EmailEnvoyeDto;
import gestionAssociations.dto.filter.EmailEnvoyeFilter;
import gestionAssociations.entity.AssociationEntity;
import gestionAssociations.entity.EmailEnvoyeEntity;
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
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
    BrevoEmailServiceImpl brevoEmailService; // used to send emails via Brevo HTTP API

    @NonFinal
    @Value("${app.mail.destinataire-contact}")
    String destinataireContact;

    // Back-office email sending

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

        String statut = sendEmailViaBrevo(dto.getDestinataire(), dto.getSujet(), dto.getContenu());
        entity.setStatutEnvoi(statut);

        EmailEnvoyeEntity saved = emailEnvoyeRepository.save(entity);
        log.info("sendEmail ok - id: {}, destinataire: {}, statut: {}",
                saved.getId(), saved.getDestinataire(), statut);
        return emailEnvoyeMapper.toDto(saved);
    }

    // Public contact form email sending

    @Override
    public EmailEnvoyeDto sendContactEmail(EmailEnvoyeDto dto) {

        ValidationUtils.validateEmail(dto.getDestinataire());

        String formattedSubject = "[Contact Site] " + dto.getSujet();
        String formattedContent = "Message from: " + dto.getNomExpediteur()
                + " <" + dto.getDestinataire() + ">\n\n"
                + dto.getContenu();

        String statut = sendEmailViaBrevo(destinataireContact, formattedSubject, formattedContent);

        EmailEnvoyeEntity entity = EmailEnvoyeEntity.builder()
                .nomExpediteur(dto.getNomExpediteur())
                .destinataire(destinataireContact)
                .sujet(formattedSubject)
                .contenu(formattedContent)
                .statutEnvoi(statut)
                .build();

        EmailEnvoyeEntity saved = emailEnvoyeRepository.save(entity);
        log.info("sendContactEmail ok - id: {}, expediteur: {}, statut: {}",
                saved.getId(), saved.getNomExpediteur(), statut);
        return emailEnvoyeMapper.toDto(saved);
    }

    // Read operations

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
    public void deleteEmail(Long id) {

        EmailEnvoyeEntity entity = getEmailOrThrow(id);

        if (!securityUtils.isSuperAdmin() && entity.getAssociation() != null) {
            checkAdminOwnsAssociation(entity.getAssociation().getId());
        }

        emailEnvoyeRepository.delete(entity);
        log.info("deleteEmail ok - id: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EmailEnvoyeDto> getEmailsByFilters(EmailEnvoyeFilter filter, Pageable pageable) {

        // Restrict results to the current user's associations
        if (!securityUtils.isSuperAdmin()) {
            if (filter.getAssociationId() != null) {
                checkAdminOwnsAssociation(filter.getAssociationId());
            } else {
                filter.setAssociationId(securityUtils.getCurrentUser().getId());
            }
        }

        Page<EmailEnvoyeDto> result = emailEnvoyeRepository
                .findAllByFilters(filter, pageable)
                .map(emailEnvoyeMapper::toDto);

        log.info("getEmailsByFilters ok - total: {}", result.getTotalElements());
        return result;
    }

    // Private helpers

    private String sendEmailViaBrevo(String destinataire, String sujet, String contenu) {
        // Send email via Brevo HTTP API instead of SMTP
        boolean ok = brevoEmailService.envoyerEmail(destinataire, sujet, contenu);
        return ok ? SUCCES : ECHEC;
    }

    private void checkAdminOwnsAssociation(Long associationId) {
        if (!associationRepository.existsByIdAndUserAssociationRolesUserId(
                associationId, securityUtils.getCurrentUser().getId())) {
            throw new AccessDeniedException("Access denied: you do not belong to this association");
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