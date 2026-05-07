package gestionAssociations.services.impl;

import gestionAssociations.dto.CotisationConfigDto;
import gestionAssociations.entity.AssociationEntity;
import gestionAssociations.entity.CotisationConfigEntity;
import gestionAssociations.entity.UserEntity;
import gestionAssociations.exception.ResourceNotFoundException;
import gestionAssociations.mapper.CotisationConfigMapper;
import gestionAssociations.repository.AssociationRepository;
import gestionAssociations.repository.CotisationConfigRepository;
import gestionAssociations.security.SecurityUtils;
import gestionAssociations.services.CotisationConfigService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CotisationConfigServiceImpl implements CotisationConfigService {

    static final String COTISATION_CONFIG = "CotisationConfig";
    static final String ASSOCIATION       = "Association";

    final CotisationConfigRepository cotisationConfigRepository;
    final AssociationRepository      associationRepository;
    final CotisationConfigMapper     cotisationConfigMapper;
    final SecurityUtils              securityUtils; // ✅ AJOUTÉ

    @Override
    public CotisationConfigDto createConfig(CotisationConfigDto dto) {

        // ✅ ADMIN ne peut créer que pour ses associations
        if (!securityUtils.isSuperAdmin()) {
            checkAdminOwnsAssociation(dto.getAssociationId());
        }

        if (cotisationConfigRepository.findByAssociationId(dto.getAssociationId()).isPresent()) {
            throw new IllegalArgumentException(
                    "Une configuration existe déjà pour l'association id=" + dto.getAssociationId());
        }

        AssociationEntity association = associationRepository.findById(dto.getAssociationId())
                .orElseThrow(() -> new ResourceNotFoundException(ASSOCIATION, dto.getAssociationId()));

        CotisationConfigEntity entity = cotisationConfigMapper.toEntity(dto);
        entity.setAssociation(association);

        CotisationConfigEntity saved = cotisationConfigRepository.save(entity);
        log.info("createConfig ok - id: {}, associationId: {}", saved.getId(), saved.getAssociation().getId());
        return cotisationConfigMapper.toDto(saved);
    }

    @Override
    public CotisationConfigDto updateConfig(Long associationId, CotisationConfigDto dto) {

        // ✅ ADMIN ne peut modifier que ses associations
        if (!securityUtils.isSuperAdmin()) {
            checkAdminOwnsAssociation(associationId);
        }

        CotisationConfigEntity existing = cotisationConfigRepository.findByAssociationId(associationId)
                .orElseThrow(() -> new ResourceNotFoundException(COTISATION_CONFIG, associationId));

        existing.setMontantDefaut(dto.getMontantDefaut());
        existing.setPeriodicite(dto.getPeriodicite());
        existing.setJourLimitePaiement(dto.getJourLimitePaiement());
        existing.setPenaliteRetard(dto.getPenaliteRetard());
        existing.setDelaiRappelJours(dto.getDelaiRappelJours());

        CotisationConfigEntity updated = cotisationConfigRepository.save(existing);
        log.info("updateConfig ok - id: {}, associationId: {}", updated.getId(), associationId);
        return cotisationConfigMapper.toDto(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public CotisationConfigDto getConfigByAssociation(Long associationId) {

        // ✅ ADMIN ne peut voir que ses associations
        if (!securityUtils.isSuperAdmin()) {
            checkAdminOwnsAssociation(associationId);
        }

        CotisationConfigDto dto = cotisationConfigMapper.toDto(
                cotisationConfigRepository.findByAssociationId(associationId)
                        .orElseThrow(() -> new ResourceNotFoundException(COTISATION_CONFIG, associationId)));

        log.info("getConfigByAssociation ok - associationId: {}", associationId);
        return dto;
    }

    @Override
    public CotisationConfigDto deleteConfig(Long associationId) {

        // ✅ ADMIN ne peut supprimer que ses associations
        if (!securityUtils.isSuperAdmin()) {
            checkAdminOwnsAssociation(associationId);
        }

        CotisationConfigDto deletedConfig = getConfigByAssociation(associationId);
        cotisationConfigRepository.deleteByAssociationId(associationId);
        log.info("deleteConfig ok - associationId: {}", associationId);
        return deletedConfig;
    }

    // -------------------------------------------------------------------------
    // Helper privé
    // -------------------------------------------------------------------------

    private void checkAdminOwnsAssociation(Long associationId) {
        UserEntity currentUser = securityUtils.getCurrentUser();
        boolean owns = currentUser.getUserAssociationRoles().stream()
                .anyMatch(uar -> uar.getAssociation().getId().equals(associationId));
        if (!owns) {
            throw new SecurityException("Accès refusé : vous n'appartenez pas à cette association");
        }
    }
}