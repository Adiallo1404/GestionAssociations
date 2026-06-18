package gestionAssociations.services.impl;

import gestionAssociations.dto.CotisationConfigDto;
import gestionAssociations.entity.AssociationEntity;
import gestionAssociations.entity.CotisationConfigEntity;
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
import org.springframework.security.access.AccessDeniedException;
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

    CotisationConfigRepository cotisationConfigRepository;
    AssociationRepository      associationRepository;
    CotisationConfigMapper     cotisationConfigMapper;
    SecurityUtils              securityUtils;

    @Override
    public CotisationConfigDto createConfig(CotisationConfigDto dto) {

        // Non-super-admins can only create configs for their own associations
        if (!securityUtils.isSuperAdmin()) {
            checkAdminOwnsAssociation(dto.getAssociationId());
        }

        if (cotisationConfigRepository.existsByAssociationId(dto.getAssociationId())) {
            throw new IllegalArgumentException(
                    "A configuration already exists for association id=" + dto.getAssociationId());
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

        // Non-super-admins can only update configs for their own associations
        if (!securityUtils.isSuperAdmin()) {
            checkAdminOwnsAssociation(associationId);
        }

        CotisationConfigEntity existing = cotisationConfigRepository.findByAssociationId(associationId)
                .orElseThrow(() -> new ResourceNotFoundException(COTISATION_CONFIG, associationId));

        // Delegate field mapping to the mapper to avoid manual setter chains
        cotisationConfigMapper.updateEntity(dto, existing);

        CotisationConfigEntity updated = cotisationConfigRepository.save(existing);
        log.info("updateConfig ok - id: {}, associationId: {}", updated.getId(), associationId);
        return cotisationConfigMapper.toDto(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public CotisationConfigDto getConfigByAssociation(Long associationId) {

        // Non-super-admins can only read configs for their own associations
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
    public void deleteConfig(Long associationId) {

        // Non-super-admins can only delete configs for their own associations
        if (!securityUtils.isSuperAdmin()) {
            checkAdminOwnsAssociation(associationId);
        }

        // Verify the config exists before attempting deletion
        if (!cotisationConfigRepository.existsByAssociationId(associationId)) {
            throw new ResourceNotFoundException(COTISATION_CONFIG, associationId);
        }

        cotisationConfigRepository.deleteByAssociationId(associationId);
        log.info("deleteConfig ok - associationId: {}", associationId);
    }

    /**
     * Verifies that the currently authenticated user belongs to the given association.
     * Throws AccessDeniedException if the check fails — mapped to 403 by Spring Security.
     */
    private void checkAdminOwnsAssociation(Long associationId) {
        // Query directly in DB rather than loading the full collection in memory
        if (!associationRepository.existsByIdAndUserAssociationRolesUserId(
                associationId, securityUtils.getCurrentUser().getId())) {
            throw new AccessDeniedException("Access denied: you do not belong to this association");
        }
    }
}