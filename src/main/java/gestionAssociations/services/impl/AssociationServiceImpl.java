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
import gestionAssociations.utils.CurrencyUtils;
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
    AssociationMapper associationMapper;
    SecurityUtils securityUtils;

    @Override
    public AssociationDto createAssociation(
            AssociationDto associationDto) {

        if (!securityUtils.isSuperAdmin()) {
            throw new AccessDeniedException(
                    "Only SUPER_ADMIN can create an association"
            );
        }

        AssociationEntity entity =
                associationMapper.toEntity(associationDto);

        entity.setReferenceCurrency(
                CurrencyUtils.normalize(associationDto.getReferenceCurrency()));
        Long parentId = associationDto.getParentAssociationId();
        if (parentId != null) {
            getAssociationOrThrow(parentId);
            entity.setParentAssociationId(parentId);
        }

        AssociationEntity saved =
                associationRepository.save(entity);

        log.info(
                "createAssociation end ok - id: {}",
                saved.getId()
        );

        return associationMapper.toDto(saved);
    }

    @Override
    public AssociationDto updateAssociation(
            Long id,
            AssociationDto associationDto) {

        AssociationEntity existing =
                getAssociationOrThrow(id);

        securityUtils.checkAssociationAdminAccess(id);

        // Hierarchy is assigned at creation; existing links are preserved.
        if (associationDto.getParentAssociationId() != null
                && !java.util.Objects.equals(existing.getParentAssociationId(),
                associationDto.getParentAssociationId())) {
            throw new IllegalArgumentException(
                    "Changing the parent association requires a dedicated migration");
        }

        configureReferenceCurrency(
                existing,
                associationDto.getReferenceCurrency()
        );

        associationMapper.updateEntity(
                associationDto,
                existing
        );

        AssociationEntity updated =
                associationRepository.save(existing);

        log.info(
                "updateAssociation end ok - id: {}",
                updated.getId()
        );

        return associationMapper.toDto(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public AssociationDto getAssociationById(Long id) {

        AssociationEntity entity =
                getAssociationOrThrow(id);

        if (!securityUtils.isSuperAdmin()) {
            checkAssociationMembership(id);
        }

        log.info(
                "getAssociationById end ok - id: {}",
                id
        );

        return associationMapper.toDto(entity);
    }

    @Override
    public void deleteAssociation(Long id) {

        if (!securityUtils.isSuperAdmin()) {
            throw new AccessDeniedException(
                    "Only SUPER_ADMIN can delete an association"
            );
        }

        if (!associationRepository.existsById(id)) {
            throw new ResourceNotFoundException(
                    ASSOCIATION,
                    id
            );
        }

        if (associationRepository.existsByParentAssociationId(id)) {
            throw new IllegalArgumentException(
                    "Cannot delete an association with child associations");
        }

        associationRepository.deleteById(id);

        log.info(
                "deleteAssociation end ok - id: {}",
                id
        );
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AssociationDto> getAssociationsByFilters(
            AssociationFilter filter,
            Pageable pageable) {

        if (!securityUtils.isSuperAdmin()) {

            UserEntity currentUser =
                    securityUtils.getCurrentUser();

            filter.setUserId(currentUser.getId());
        }

        Page<AssociationDto> result =
                associationRepository
                        .findAllByFilters(filter, pageable)
                        .map(associationMapper::toDto);

        log.info(
                "getAssociationsByFilters end ok - total: {}",
                result.getTotalElements()
        );

        return result;
    }

    private void configureReferenceCurrency(
            AssociationEntity association,
            String requestedCurrency) {

        // Preserve the existing currency when omitted.
        if (requestedCurrency == null) {
            return;
        }

        String normalized =
                CurrencyUtils.normalize(requestedCurrency);

        String currentCurrency =
                association.getReferenceCurrency();

        // Currency changes require a dedicated financial migration.
        if (currentCurrency != null
                && !currentCurrency.equals(normalized)) {

            throw new IllegalArgumentException(
                    "Changing the reference currency requires "
                            + "a dedicated financial migration"
            );
        }

        association.setReferenceCurrency(normalized);
    }

    private void checkAssociationMembership(
            Long associationId) {

        if (!associationRepository
                .existsByIdAndUserAssociationRolesUserId(
                        associationId,
                        securityUtils.getCurrentUser().getId()
                )) {

            throw new AccessDeniedException(
                    "Access denied: you do not belong "
                            + "to this association"
            );
        }
    }

    private AssociationEntity getAssociationOrThrow(Long id) {

        return associationRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                ASSOCIATION,
                                id
                        )
                );
    }
}