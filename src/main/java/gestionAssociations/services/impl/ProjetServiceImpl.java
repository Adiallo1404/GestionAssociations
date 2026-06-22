package gestionAssociations.services.impl;

import gestionAssociations.dto.DepenseProjetDto;
import gestionAssociations.dto.PartenaireProjetDto;
import gestionAssociations.dto.ProjetDto;
import gestionAssociations.dto.filter.ProjetFilter;
import gestionAssociations.entity.*;
import gestionAssociations.exception.ResourceNotFoundException;
import gestionAssociations.mapper.DepenseProjetMapper;
import gestionAssociations.mapper.PartenaireProjetMapper;
import gestionAssociations.mapper.ProjetMapper;
import gestionAssociations.repository.*;
import gestionAssociations.security.SecurityUtils;
import gestionAssociations.services.ProjetService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ProjetServiceImpl implements ProjetService {

    static final String PROJET      = "Projet";
    static final String DEPENSE     = "DepenseProjet";
    static final String PARTENAIRE  = "PartenaireProjet";
    static final String ASSOCIATION = "Association";
    static final String MEMBER      = "Member";

    ProjetRepository           projetRepository;
    DepenseProjetRepository    depenseRepository;
    PartenaireProjetRepository partenaireRepository;
    AssociationRepository      associationRepository;
    MemberRepository           memberRepository;
    ProjetMapper               projetMapper;
    DepenseProjetMapper        depenseMapper;
    PartenaireProjetMapper     partenaireMapper;
    SecurityUtils              securityUtils;

    @Override
    public ProjetDto createProjet(ProjetDto dto) {

        if (!securityUtils.isSuperAdmin()) {
            // Force associationId from security context — never trust the DTO
            Long adminAssociationId = securityUtils.getCurrentUserAssociationId();
            if (adminAssociationId == null) {
                throw new AccessDeniedException("No association configured for this admin");
            }
            dto.setAssociationId(adminAssociationId);
            checkAdminOwnsAssociation(adminAssociationId);
        }

        AssociationEntity association = associationRepository.findById(dto.getAssociationId())
                .orElseThrow(() -> new ResourceNotFoundException(ASSOCIATION, dto.getAssociationId()));

        ProjetEntity entity = projetMapper.toEntity(dto);
        entity.setAssociation(association);

        if (dto.getChefDeProjetId() != null) {
            MemberEntity chef = memberRepository.findById(dto.getChefDeProjetId())
                    .orElseThrow(() -> new ResourceNotFoundException(MEMBER, dto.getChefDeProjetId()));

            // Prevent assigning a project manager from a different association
            if (!chef.getAssociation().getId().equals(association.getId())) {
                throw new IllegalArgumentException(
                        "The project manager must belong to the same association as the project");
            }

            entity.setChefDeProjet(chef);
        }

        ProjetEntity saved = projetRepository.save(entity);
        log.info("createProjet ok - id: {}, nom: {}", saved.getId(), saved.getNom());
        return enrichWithTotaux(projetMapper.toDto(saved), saved);
    }

    @Override
    public ProjetDto updateProjet(Long id, ProjetDto dto) {

        ProjetEntity existing = projetRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(PROJET, id));

        if (!securityUtils.isSuperAdmin()) {
            checkAdminOwnsAssociation(existing.getAssociation().getId());
        }

        // Delegate field mapping to the mapper to avoid manual setter chains
        projetMapper.updateEntity(dto, existing);

        if (dto.getChefDeProjetId() != null) {
            MemberEntity chef = memberRepository.findById(dto.getChefDeProjetId())
                    .orElseThrow(() -> new ResourceNotFoundException(MEMBER, dto.getChefDeProjetId()));

            // Prevent assigning a project manager from a different association
            if (!chef.getAssociation().getId().equals(existing.getAssociation().getId())) {
                throw new IllegalArgumentException(
                        "The project manager must belong to the same association as the project");
            }

            existing.setChefDeProjet(chef);
        } else {
            existing.setChefDeProjet(null);
        }

        ProjetEntity updated = projetRepository.save(existing);
        log.info("updateProjet ok - id: {}", updated.getId());
        return enrichWithTotaux(projetMapper.toDto(updated), updated);
    }

    @Override
    @Transactional(readOnly = true)
    public ProjetDto getProjetById(Long id) {

        ProjetEntity entity = projetRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(PROJET, id));

        if (!securityUtils.isSuperAdmin()) {
            checkAdminOwnsAssociation(entity.getAssociation().getId());
        }

        ProjetDto dto = projetMapper.toDto(entity);
        dto.setDepenses(entity.getDepenses().stream().map(depenseMapper::toDto).toList());
        dto.setPartenaires(entity.getPartenaires().stream().map(partenaireMapper::toDto).toList());
        log.info("getProjetById ok - id: {}", id);
        return enrichWithTotaux(dto, entity);
    }

    @Override
    public void deleteProjet(Long id) {

        ProjetEntity entity = projetRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(PROJET, id));

        if (!securityUtils.isSuperAdmin()) {
            checkAdminOwnsAssociation(entity.getAssociation().getId());
        }

        projetRepository.delete(entity);
        log.info("deleteProjet ok - id: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProjetDto> getProjetsByFilters(ProjetFilter filter, Pageable pageable) {

        if (!securityUtils.isSuperAdmin()) {
            // Restrict results to all associations the current user belongs to
            Set<Long> associationIds = associationRepository
                    .findIdsByUserId(securityUtils.getCurrentUser().getId());
            if (associationIds.isEmpty()) {
                throw new AccessDeniedException("No association found for current user");
            }
            filter.setAssociationIds(associationIds);
        }

        Page<ProjetDto> projets = projetRepository
                .findAllByFilters(filter, pageable)
                .map(e -> enrichWithTotaux(projetMapper.toDto(e), e));

        log.info("getProjetsByFilters ok - total: {}", projets.getTotalElements());
        return projets;
    }

    @Override
    public DepenseProjetDto addDepense(Long projetId, DepenseProjetDto dto) {

        ProjetEntity projet = projetRepository.findById(projetId)
                .orElseThrow(() -> new ResourceNotFoundException(PROJET, projetId));

        if (!securityUtils.isSuperAdmin()) {
            checkAdminOwnsAssociation(projet.getAssociation().getId());
        }

        DepenseProjetEntity entity = depenseMapper.toEntity(dto);
        entity.setProjet(projet);
        DepenseProjetEntity saved = depenseRepository.save(entity);
        log.info("addDepense ok - projetId: {}, montant: {}", projetId, saved.getMontant());
        return depenseMapper.toDto(saved);
    }

    @Override
    public DepenseProjetDto updateDepense(Long depenseId, DepenseProjetDto dto) {

        DepenseProjetEntity existing = depenseRepository.findById(depenseId)
                .orElseThrow(() -> new ResourceNotFoundException(DEPENSE, depenseId));

        if (!securityUtils.isSuperAdmin()) {
            checkAdminOwnsAssociation(existing.getProjet().getAssociation().getId());
        }

        // Delegate field mapping to the mapper to avoid manual setter chains
        depenseMapper.updateEntity(dto, existing);

        DepenseProjetEntity updated = depenseRepository.save(existing);
        log.info("updateDepense ok - id: {}", updated.getId());
        return depenseMapper.toDto(updated);
    }

    @Override
    public void deleteDepense(Long depenseId) {

        DepenseProjetEntity entity = depenseRepository.findById(depenseId)
                .orElseThrow(() -> new ResourceNotFoundException(DEPENSE, depenseId));

        if (!securityUtils.isSuperAdmin()) {
            checkAdminOwnsAssociation(entity.getProjet().getAssociation().getId());
        }

        depenseRepository.delete(entity);
        log.info("deleteDepense ok - id: {}", depenseId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DepenseProjetDto> getDepensesByProjet(Long projetId) {

        ProjetEntity projet = projetRepository.findById(projetId)
                .orElseThrow(() -> new ResourceNotFoundException(PROJET, projetId));

        // ADMIN and USER can only view expenses from projects in their own associations
        if (!securityUtils.isSuperAdmin()) {
            checkAdminOwnsAssociation(projet.getAssociation().getId());
        }

        return depenseRepository.findByProjetId(projetId)
                .stream()
                .map(depenseMapper::toDto)
                .toList();
    }

    @Override
    public PartenaireProjetDto addPartenaire(Long projetId, PartenaireProjetDto dto) {

        ProjetEntity projet = projetRepository.findById(projetId)
                .orElseThrow(() -> new ResourceNotFoundException(PROJET, projetId));

        if (!securityUtils.isSuperAdmin()) {
            checkAdminOwnsAssociation(projet.getAssociation().getId());
        }

        PartenaireProjetEntity entity = partenaireMapper.toEntity(dto);
        entity.setProjet(projet);
        PartenaireProjetEntity saved = partenaireRepository.save(entity);
        log.info("addPartenaire ok - projetId: {}, nom: {}", projetId, saved.getNom());
        return partenaireMapper.toDto(saved);
    }

    @Override
    public PartenaireProjetDto updatePartenaire(Long partenaireId, PartenaireProjetDto dto) {

        PartenaireProjetEntity existing = partenaireRepository.findById(partenaireId)
                .orElseThrow(() -> new ResourceNotFoundException(PARTENAIRE, partenaireId));

        if (!securityUtils.isSuperAdmin()) {
            checkAdminOwnsAssociation(existing.getProjet().getAssociation().getId());
        }

        // Delegate field mapping to the mapper to avoid manual setter chains
        partenaireMapper.updateEntity(dto, existing);

        PartenaireProjetEntity updated = partenaireRepository.save(existing);
        log.info("updatePartenaire ok - id: {}", updated.getId());
        return partenaireMapper.toDto(updated);
    }

    @Override
    public void deletePartenaire(Long partenaireId) {

        PartenaireProjetEntity entity = partenaireRepository.findById(partenaireId)
                .orElseThrow(() -> new ResourceNotFoundException(PARTENAIRE, partenaireId));

        if (!securityUtils.isSuperAdmin()) {
            checkAdminOwnsAssociation(entity.getProjet().getAssociation().getId());
        }

        partenaireRepository.delete(entity);
        log.info("deletePartenaire ok - id: {}", partenaireId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PartenaireProjetDto> getPartenairesByProjet(Long projetId) {

        ProjetEntity projet = projetRepository.findById(projetId)
                .orElseThrow(() -> new ResourceNotFoundException(PROJET, projetId));

        // ADMIN and USER can only view partners from projects in their own associations
        if (!securityUtils.isSuperAdmin()) {
            checkAdminOwnsAssociation(projet.getAssociation().getId());
        }

        return partenaireRepository.findByProjetId(projetId)
                .stream()
                .map(partenaireMapper::toDto)
                .toList();
    }

    // Enriches the DTO with the total expenses amount computed from the database
    private ProjetDto enrichWithTotaux(ProjetDto dto, ProjetEntity entity) {
        dto.setTotalDepenses(depenseRepository.sumMontantByProjetId(entity.getId()));
        return dto;
    }

    /**
     * Verifies that the currently authenticated user belongs to the given association.
     * Throws AccessDeniedException if the check fails — mapped to 403 by Spring Security.
     */
    private void checkAdminOwnsAssociation(Long associationId) {
        if (!associationRepository.existsByIdAndUserAssociationRolesUserId(
                associationId, securityUtils.getCurrentUser().getId())) {
            throw new AccessDeniedException("Access denied: you do not belong to this association");
        }
    }
}