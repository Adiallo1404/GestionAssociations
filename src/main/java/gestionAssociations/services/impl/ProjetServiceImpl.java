package gestionAssociations.services.impl;

import gestionAssociations.utils.CurrencyUtils;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import java.math.BigDecimal;
import java.math.RoundingMode;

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
    EntityManager entityManager;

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

        securityUtils.checkAssociationAdminAccess(association.getId());
        dto.setDevise(CurrencyUtils.normalize(dto.getDevise()));
        validateMoney(dto.getBudget(), dto.getDevise(), false);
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

        ProjetEntity existing = getProjetForUpdate(id);

        securityUtils.checkAssociationAdminAccess(existing.getAssociation().getId());

        // Delegate field mapping to the mapper to avoid manual setter chains
        if (dto.getAssociationId() != null && !dto.getAssociationId().equals(existing.getAssociation().getId())) {
            throw new IllegalArgumentException("The project association cannot be changed");
        }
        String current = CurrencyUtils.normalize(existing.getDevise());
        String requested = dto.getDevise() == null ? current : CurrencyUtils.normalize(dto.getDevise());
        if (!current.equals(requested) && !existing.getDepenses().isEmpty()) {
            throw new IllegalStateException("Project currency cannot be changed after recording expenses");
        }
        validateMoney(dto.getBudget() == null ? existing.getBudget() : dto.getBudget(), requested, false);
        dto.setDevise(requested);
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

        ProjetEntity entity = getProjetForUpdate(id);

        securityUtils.checkAssociationAdminAccess(entity.getAssociation().getId());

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

        ProjetEntity projet = getProjetForUpdate(projetId);

        securityUtils.checkAssociationAdminAccess(projet.getAssociation().getId());

        validateMoney(dto.getMontant(), CurrencyUtils.normalize(projet.getDevise()), true);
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

        securityUtils.checkAssociationAdminAccess(existing.getProjet().getAssociation().getId());

        // Delegate field mapping to the mapper to avoid manual setter chains
        ProjetEntity projet = getProjetForUpdate(existing.getProjet().getId());
        entityManager.refresh(existing);
        validateMoney(dto.getMontant() == null ? existing.getMontant() : dto.getMontant(), CurrencyUtils.normalize(projet.getDevise()), true);
        depenseMapper.updateEntity(dto, existing);
        existing.setProjet(projet);

        DepenseProjetEntity updated = depenseRepository.save(existing);
        log.info("updateDepense ok - id: {}", updated.getId());
        return depenseMapper.toDto(updated);
    }

    @Override
    public void deleteDepense(Long depenseId) {

        DepenseProjetEntity entity = depenseRepository.findById(depenseId)
                .orElseThrow(() -> new ResourceNotFoundException(DEPENSE, depenseId));

        securityUtils.checkAssociationAdminAccess(entity.getProjet().getAssociation().getId());

        getProjetForUpdate(entity.getProjet().getId());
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

        securityUtils.checkAssociationAdminAccess(projet.getAssociation().getId());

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

        securityUtils.checkAssociationAdminAccess(existing.getProjet().getAssociation().getId());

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

        securityUtils.checkAssociationAdminAccess(entity.getProjet().getAssociation().getId());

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

    private ProjetEntity getProjetForUpdate(Long id) {
        ProjetEntity projet = entityManager.find(ProjetEntity.class, id, LockModeType.PESSIMISTIC_WRITE);
        if (projet == null) throw new ResourceNotFoundException(PROJET, id);
        return projet;
    }

    private void validateMoney(BigDecimal amount, String currency, boolean positive) {
        if (amount == null && !positive) return;
        if (amount == null || amount.signum() < 0 || (positive && amount.signum() == 0)
                || amount.compareTo(new BigDecimal("10000000000000")) >= 0) {
            throw new IllegalArgumentException("Invalid project financial amount");
        }
        try {
            amount.setScale(Math.min(2, CurrencyUtils.getFractionDigits(currency)), RoundingMode.UNNECESSARY);
        } catch (ArithmeticException ex) {
            throw new IllegalArgumentException("Invalid monetary precision for " + currency, ex);
        }
    }
}
