package gestionAssociations.services.impl;

import gestionAssociations.dto.AssociationDto;
import gestionAssociations.dto.filter.AssociationFilter;
import gestionAssociations.entity.AssociationEntity;
import gestionAssociations.entity.UserEntity;
import gestionAssociations.exception.ResourceNotFoundException;
import gestionAssociations.mapper.AssociationMapper;
import gestionAssociations.repository.AssociationRepository;
import gestionAssociations.security.SecurityUtils;
import gestionAssociations.services.AssociationService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AssociationServiceImpl implements AssociationService {

    static final String ASSOCIATION = "Association";

    AssociationRepository associationRepository;
    AssociationMapper associationMapper;
    SecurityUtils securityUtils;

    @Override
    public AssociationDto createAssociation(AssociationDto associationDto) {

        // ✅ Seul SUPER_ADMIN peut créer une association
        if (!securityUtils.isSuperAdmin()) {
            throw new SecurityException("Seul le SUPER_ADMIN peut créer une association");
        }

        AssociationEntity saved = associationRepository.save(associationMapper.toEntity(associationDto));
        log.info("createAssociation end ok - id: {}", saved.getId());
        return associationMapper.toDto(saved);
    }

    @Override
    public AssociationDto updateAssociation(Long id, AssociationDto associationDto) {

        AssociationEntity existing = associationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ASSOCIATION, id));

        // ✅ ADMIN ne peut modifier que ses propres associations
        if (!securityUtils.isSuperAdmin()) {
            checkAdminOwnsAssociation(id);
        }

        associationDto.setId(id);
        AssociationEntity updated = associationRepository.save(associationMapper.toEntity(associationDto));
        log.info("updateAssociation end ok - id: {}", updated.getId());
        return associationMapper.toDto(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public AssociationDto getAssociationById(Long id) {

        AssociationEntity entity = associationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ASSOCIATION, id));

        // ✅ USER et ADMIN ne voient que leurs associations
        if (!securityUtils.isSuperAdmin()) {
            checkUserBelongsToAssociation(id);
        }

        log.info("getAssociationById end ok - id: {}", id);
        return associationMapper.toDto(entity);
    }

    @Override
    public AssociationDto deleteAssociation(Long id) {

        // ✅ Seul SUPER_ADMIN peut supprimer
        if (!securityUtils.isSuperAdmin()) {
            throw new SecurityException("Seul le SUPER_ADMIN peut supprimer une association");
        }

        AssociationDto deletedAssociation = getAssociationById(id);
        associationRepository.deleteById(id);
        log.info("deleteAssociation end ok - id: {}", id);
        return deletedAssociation;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AssociationDto> getAssociationsByFilters(AssociationFilter filter, Pageable pageable) {

        // ✅ ADMIN et USER ne voient que leurs associations
        if (!securityUtils.isSuperAdmin()) {
            UserEntity currentUser = securityUtils.getCurrentUser();
            // Forcer le filtre sur les associations de l'utilisateur connecté
            filter.setUserId(currentUser.getId());
        }

        Page<AssociationDto> associations = associationRepository
                .findAllByFilters(filter, pageable)
                .map(associationMapper::toDto);

        log.info("getAssociationsByFilters end ok - total: {}", associations.getTotalElements());
        return associations;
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

    private void checkUserBelongsToAssociation(Long associationId) {
        checkAdminOwnsAssociation(associationId); // même logique
    }
}