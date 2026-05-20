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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ProjetServiceImpl implements ProjetService {

    static final String PROJET     = "Projet";
    static final String DEPENSE    = "DepenseProjet";
    static final String PARTENAIRE = "PartenaireProjet";

    ProjetRepository           projetRepository;
    DepenseProjetRepository    depenseRepository;
    PartenaireProjetRepository partenaireRepository;
    AssociationRepository      associationRepository;
    MemberRepository           memberRepository;
    ProjetMapper               projetMapper;
    DepenseProjetMapper        depenseMapper;
    PartenaireProjetMapper     partenaireMapper;
    SecurityUtils              securityUtils;

    // ── Projets ──────────────────────────────────────────────────────────────

    @Override
    public ProjetDto createProjet(ProjetDto dto) {

        if (!securityUtils.isSuperAdmin()) {
            // 1. Récupérer l'associationId de l'admin connecté (source de vérité)
            Long adminAssociationId = securityUtils.getCurrentUserAssociationId();
            if (adminAssociationId == null) {
                throw new SecurityException("Admin sans association configurée");
            }
            // 2. Forcer l'associationId — ne pas faire confiance au DTO
            dto.setAssociationId(adminAssociationId);
            // 3. Vérifier quand même la cohérence
            checkAdminOwnsAssociation(adminAssociationId);
        }

        AssociationEntity association = associationRepository.findById(dto.getAssociationId())
                .orElseThrow(() -> new ResourceNotFoundException("Association", dto.getAssociationId()));

        ProjetEntity entity = projetMapper.toEntity(dto);
        entity.setAssociation(association);

        if (dto.getChefDeProjetId() != null) {
            MemberEntity chef = memberRepository.findById(dto.getChefDeProjetId())
                    .orElseThrow(() -> new ResourceNotFoundException("Member", dto.getChefDeProjetId()));
            entity.setChefDeProjet(chef);
        }

        ProjetEntity saved = projetRepository.save(entity);
        log.info("createProjet end ok - id: {}, nom: {}", saved.getId(), saved.getNom());
        return enrichWithTotaux(projetMapper.toDto(saved), saved);
    }

    @Override
    public ProjetDto updateProjet(Long id, ProjetDto dto) {

        ProjetEntity existing = projetRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(PROJET, id));

        if (!securityUtils.isSuperAdmin()) {
            checkAdminOwnsAssociation(existing.getAssociation().getId());
        }

        existing.setNom(dto.getNom());
        existing.setDescription(dto.getDescription());
        existing.setStatut(dto.getStatut());
        existing.setDateDebut(dto.getDateDebut());
        existing.setDateFin(dto.getDateFin());
        existing.setBudget(dto.getBudget());
        existing.setDevise(dto.getDevise());

        if (dto.getChefDeProjetId() != null) {
            MemberEntity chef = memberRepository.findById(dto.getChefDeProjetId())
                    .orElseThrow(() -> new ResourceNotFoundException("Member", dto.getChefDeProjetId()));
            existing.setChefDeProjet(chef);
        } else {
            existing.setChefDeProjet(null);
        }

        ProjetEntity updated = projetRepository.save(existing);
        log.info("updateProjet end ok - id: {}", updated.getId());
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
        log.info("getProjetById end ok - id: {}", id);
        return enrichWithTotaux(dto, entity);
    }

    @Override
    public ProjetDto deleteProjet(Long id) {

        ProjetEntity entity = projetRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(PROJET, id));

        if (!securityUtils.isSuperAdmin()) {
            checkAdminOwnsAssociation(entity.getAssociation().getId());
        }

        ProjetDto dto = projetMapper.toDto(entity);
        projetRepository.delete(entity);
        log.info("deleteProjet end ok - id: {}", id);
        return dto;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProjetDto> getProjetsByFilters(ProjetFilter filter, Pageable pageable) {

        // ✅ ADMIN et USER ne voient que leurs projets
        if (!securityUtils.isSuperAdmin()) {
            UserEntity currentUser = securityUtils.getCurrentUser();
            Long associationId = currentUser.getUserAssociationRoles().stream()
                    .map(uar -> uar.getAssociation().getId())
                    .findFirst()
                    .orElseThrow(() -> new SecurityException("Aucune association trouvée"));
            filter.setAssociationId(associationId);
        }

        Page<ProjetDto> projets = projetRepository
                .findAllByFilters(filter, pageable)
                .map(e -> enrichWithTotaux(projetMapper.toDto(e), e));

        log.info("getProjetsByFilters end ok - total: {}", projets.getTotalElements());
        return projets;
    }

    // ── Dépenses ─────────────────────────────────────────────────────────────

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
        log.info("addDepense end ok - projetId: {}, montant: {}", projetId, saved.getMontant());
        return depenseMapper.toDto(saved);
    }

    @Override
    public DepenseProjetDto updateDepense(Long depenseId, DepenseProjetDto dto) {

        DepenseProjetEntity existing = depenseRepository.findById(depenseId)
                .orElseThrow(() -> new ResourceNotFoundException(DEPENSE, depenseId));

        if (!securityUtils.isSuperAdmin()) {
            checkAdminOwnsAssociation(existing.getProjet().getAssociation().getId());
        }

        existing.setLibelle(dto.getLibelle());
        existing.setMontant(dto.getMontant());
        existing.setDateDepense(dto.getDateDepense());
        existing.setDescription(dto.getDescription());

        DepenseProjetEntity updated = depenseRepository.save(existing);
        log.info("updateDepense end ok - id: {}", updated.getId());
        return depenseMapper.toDto(updated);
    }

    @Override
    public DepenseProjetDto deleteDepense(Long depenseId) {

        DepenseProjetEntity entity = depenseRepository.findById(depenseId)
                .orElseThrow(() -> new ResourceNotFoundException(DEPENSE, depenseId));

        if (!securityUtils.isSuperAdmin()) {
            checkAdminOwnsAssociation(entity.getProjet().getAssociation().getId());
        }

        DepenseProjetDto dto = depenseMapper.toDto(entity);
        depenseRepository.delete(entity);
        log.info("deleteDepense end ok - id: {}", depenseId);
        return dto;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DepenseProjetDto> getDepensesByProjet(Long projetId) {

        projetRepository.findById(projetId)
                .orElseThrow(() -> new ResourceNotFoundException(PROJET, projetId));

        return depenseRepository.findByProjetId(projetId)
                .stream()
                .map(depenseMapper::toDto)
                .toList();
    }

    // ── Partenaires ──────────────────────────────────────────────────────────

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
        log.info("addPartenaire end ok - projetId: {}, nom: {}", projetId, saved.getNom());
        return partenaireMapper.toDto(saved);
    }

    @Override
    public PartenaireProjetDto updatePartenaire(Long partenaireId, PartenaireProjetDto dto) {

        PartenaireProjetEntity existing = partenaireRepository.findById(partenaireId)
                .orElseThrow(() -> new ResourceNotFoundException(PARTENAIRE, partenaireId));

        if (!securityUtils.isSuperAdmin()) {
            checkAdminOwnsAssociation(existing.getProjet().getAssociation().getId());
        }

        existing.setNom(dto.getNom());
        existing.setType(dto.getType());
        existing.setDescription(dto.getDescription());
        existing.setContact(dto.getContact());

        PartenaireProjetEntity updated = partenaireRepository.save(existing);
        log.info("updatePartenaire end ok - id: {}", updated.getId());
        return partenaireMapper.toDto(updated);
    }

    @Override
    public PartenaireProjetDto deletePartenaire(Long partenaireId) {

        PartenaireProjetEntity entity = partenaireRepository.findById(partenaireId)
                .orElseThrow(() -> new ResourceNotFoundException(PARTENAIRE, partenaireId));

        if (!securityUtils.isSuperAdmin()) {
            checkAdminOwnsAssociation(entity.getProjet().getAssociation().getId());
        }

        PartenaireProjetDto dto = partenaireMapper.toDto(entity);
        partenaireRepository.delete(entity);
        log.info("deletePartenaire end ok - id: {}", partenaireId);
        return dto;
    }

    @Override
    @Transactional(readOnly = true)
    public List<PartenaireProjetDto> getPartenairesByProjet(Long projetId) {

        projetRepository.findById(projetId)
                .orElseThrow(() -> new ResourceNotFoundException(PROJET, projetId));

        return partenaireRepository.findByProjetId(projetId)
                .stream()
                .map(partenaireMapper::toDto)
                .toList();
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private ProjetDto enrichWithTotaux(ProjetDto dto, ProjetEntity entity) {
        dto.setTotalDepenses(depenseRepository.sumMontantByProjetId(entity.getId()));
        return dto;
    }

    private void checkAdminOwnsAssociation(Long associationId) {
        UserEntity currentUser = securityUtils.getCurrentUser();
        boolean owns = currentUser.getUserAssociationRoles().stream()
                .anyMatch(uar -> uar.getAssociation().getId().equals(associationId));
        if (!owns) {
            throw new SecurityException("Accès refusé : vous n'appartenez pas à cette association");
        }
    }
}
