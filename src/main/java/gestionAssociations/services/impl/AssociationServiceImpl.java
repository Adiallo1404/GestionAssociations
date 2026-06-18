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
import org.springframework.security.access.AccessDeniedException;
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
    AssociationMapper     associationMapper;
    SecurityUtils         securityUtils;

    @Override
    public AssociationDto createAssociation(AssociationDto associationDto) {

        // Only SUPER_ADMIN can create an association
        if (!securityUtils.isSuperAdmin()) {
            throw new AccessDeniedException("Only SUPER_ADMIN can create an association");
        }

        AssociationEntity saved = associationRepository.save(associationMapper.toEntity(associationDto));
        log.info("createAssociation end ok - id: {}", saved.getId());
        return associationMapper.toDto(saved);
    }

    @Override
    public AssociationDto updateAssociation(Long id, AssociationDto associationDto) {

        AssociationEntity existing = associationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ASSOCIATION, id));

        // Only SUPER_ADMIN or the association's own admin can update
        if (!securityUtils.isSuperAdmin()) {
            checkAdminOwnsAssociation(id);
        }

        associationMapper.updateEntity(associationDto, existing);
        AssociationEntity updated = associationRepository.save(existing);
        log.info("updateAssociation end ok - id: {}", updated.getId());
        return associationMapper.toDto(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public AssociationDto getAssociationById(Long id) {

        AssociationEntity entity = associationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ASSOCIATION, id));

        // ADMIN and USER can only view associations they belong to
        if (!securityUtils.isSuperAdmin()) {
            checkAdminOwnsAssociation(id);
        }

        log.info("getAssociationById end ok - id: {}", id);
        return associationMapper.toDto(entity);
    }

    @Override
    public void deleteAssociation(Long id) {

        // Only SUPER_ADMIN can delete an association
        if (!securityUtils.isSuperAdmin()) {
            throw new AccessDeniedException("Only SUPER_ADMIN can delete an association");
        }

        if (!associationRepository.existsById(id)) {
            throw new ResourceNotFoundException(ASSOCIATION, id);
        }

        associationRepository.deleteById(id);
        log.info("deleteAssociation end ok - id: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AssociationDto> getAssociationsByFilters(AssociationFilter filter, Pageable pageable) {

        // Restrict results to the current user's associations for non-super-admins
        if (!securityUtils.isSuperAdmin()) {
            UserEntity currentUser = securityUtils.getCurrentUser();
            filter.setUserId(currentUser.getId());
        }

        Page<AssociationDto> result = associationRepository
                .findAllByFilters(filter, pageable)
                .map(associationMapper::toDto);

        log.info("getAssociationsByFilters end ok - total: {}", result.getTotalElements());
        return result;
    }

    // Private helpers

    private void checkAdminOwnsAssociation(Long associationId) {
        if (!associationRepository.existsByIdAndUserAssociationRolesUserId(
                associationId, securityUtils.getCurrentUser().getId())) {
            throw new AccessDeniedException("Access denied: you do not belong to this association");
        }
    }
}