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
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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

    final EmailEnvoyeRepository emailEnvoyeRepository;
    final AssociationRepository associationRepository;
    final EmailEnvoyeMapper     emailEnvoyeMapper;
    final SecurityUtils         securityUtils;

    @Override
    public EmailEnvoyeDto sendEmail(EmailEnvoyeDto dto) {

        // ✅ Validation email destinataire
        ValidationUtils.validateEmail(dto.getDestinataire());

        // ✅ ADMIN ne peut envoyer que depuis ses associations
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

        EmailEnvoyeEntity saved = emailEnvoyeRepository.save(entity);
        log.info("sendEmail ok - id: {}, destinataire: {}", saved.getId(), saved.getDestinataire());
        return emailEnvoyeMapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public EmailEnvoyeDto getEmailById(Long id) {

        EmailEnvoyeEntity entity = getEmailOrThrow(id);

        // ✅ ADMIN ne voit que les emails de ses associations
        if (!securityUtils.isSuperAdmin() && entity.getAssociation() != null) {
            checkAdminOwnsAssociation(entity.getAssociation().getId());
        }

        log.info("getEmailById ok - id: {}", id);
        return emailEnvoyeMapper.toDto(entity);
    }

    @Override
    public EmailEnvoyeDto deleteEmail(Long id) {

        EmailEnvoyeEntity entity = getEmailOrThrow(id);

        // ✅ ADMIN ne peut supprimer que dans ses associations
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
    public Page<EmailEnvoyeDto> getEmailsByFilters(String destinataire, String sujet,
                                                   Long associationId, Pageable pageable) {
        Long filteredAssociationId = associationId;

        // ✅ ADMIN ne voit que les emails de ses associations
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
                .destinataire(destinataire)
                .sujet(sujet)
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