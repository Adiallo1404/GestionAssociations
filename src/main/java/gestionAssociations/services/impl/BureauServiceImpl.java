package gestionAssociations.services.impl;

import gestionAssociations.dto.BureauDto;
import gestionAssociations.entity.AssociationEntity;
import gestionAssociations.entity.BureauEntity;
import gestionAssociations.entity.MemberEntity;
import gestionAssociations.entity.UserEntity;
import gestionAssociations.exception.ResourceNotFoundException;
import gestionAssociations.mapper.BureauMapper;
import gestionAssociations.repository.AssociationRepository;
import gestionAssociations.repository.BureauRepository;
import gestionAssociations.repository.MemberRepository;
import gestionAssociations.security.SecurityUtils;
import gestionAssociations.services.BureauService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BureauServiceImpl implements BureauService {

    static final String BUREAU      = "Bureau";
    static final String ASSOCIATION = "Association";
    static final String MEMBER      = "Member";

    BureauRepository      bureauRepository;
    BureauMapper          bureauMapper;
    AssociationRepository associationRepository;
    MemberRepository      memberRepository;
    SecurityUtils         securityUtils;

    // -------------------------------------------------------------------------
    // CRUD
    // -------------------------------------------------------------------------

    @Override
    public BureauDto createBureau(BureauDto bureauDto) {

        // ✅ ADMIN ne peut créer que dans ses associations
        if (!securityUtils.isSuperAdmin()) {
            checkAdminOwnsAssociation(bureauDto.getAssociationId());
        }

        // ✅ Vérifier qu'il n'y a pas déjà un poste actif pour ce membre dans cette asso
        if (bureauRepository.existsByAssociationIdAndMemberIdAndActifTrue(
                bureauDto.getAssociationId(), bureauDto.getMemberId())) {
            throw new IllegalStateException(
                    "Ce membre a déjà un poste actif dans cette association");
        }

        AssociationEntity association = associationRepository
                .findById(bureauDto.getAssociationId())
                .orElseThrow(() -> new ResourceNotFoundException(ASSOCIATION, bureauDto.getAssociationId()));

        MemberEntity member = memberRepository
                .findById(bureauDto.getMemberId())
                .orElseThrow(() -> new ResourceNotFoundException(MEMBER, bureauDto.getMemberId()));

        BureauEntity entity = bureauMapper.toEntity(bureauDto);
        entity.setAssociation(association);
        entity.setMember(member);

        BureauEntity saved = bureauRepository.save(entity);
        log.info("Bureau créé - id: {}, poste: {}", saved.getId(), saved.getPoste());
        return bureauMapper.toDto(saved);
    }

    @Override
    public BureauDto updateBureau(Long id, BureauDto bureauDto) {

        BureauEntity existing = bureauRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(BUREAU, id));

        // ✅ ADMIN ne peut modifier que dans ses associations
        if (!securityUtils.isSuperAdmin()) {
            checkAdminOwnsAssociation(existing.getAssociation().getId());
        }

        existing.setPoste(bureauDto.getPoste());
        existing.setDescription(bureauDto.getDescription());
        existing.setDateDebut(bureauDto.getDateDebut());
        existing.setDateFin(bureauDto.getDateFin());
        existing.setActif(bureauDto.isActif());

        // ✅ Changement de membre si demandé
        if (bureauDto.getMemberId() != null &&
                !bureauDto.getMemberId().equals(existing.getMember().getId())) {
            MemberEntity member = memberRepository
                    .findById(bureauDto.getMemberId())
                    .orElseThrow(() -> new ResourceNotFoundException(MEMBER, bureauDto.getMemberId()));
            existing.setMember(member);
        }

        BureauEntity updated = bureauRepository.save(existing);
        log.info("Bureau mis à jour - id: {}", updated.getId());
        return bureauMapper.toDto(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public BureauDto getBureauById(Long id) {

        BureauEntity entity = bureauRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(BUREAU, id));

        // ✅ ADMIN et USER ne voient que leur association
        if (!securityUtils.isSuperAdmin()) {
            checkAdminOwnsAssociation(entity.getAssociation().getId());
        }

        log.info("Récupération bureau - id: {}", id);
        return bureauMapper.toDto(entity);
    }

    @Override
    public BureauDto deleteBureau(Long id) {

        BureauEntity entity = bureauRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(BUREAU, id));

        // ✅ Seul ADMIN de l'asso ou SUPER_ADMIN peut supprimer
        if (!securityUtils.isSuperAdmin()) {
            checkAdminOwnsAssociation(entity.getAssociation().getId());
        }

        bureauRepository.delete(entity);
        log.info("Bureau supprimé - id: {}", id);
        return bureauMapper.toDto(entity);
    }

    // -------------------------------------------------------------------------
    // Lecture
    // -------------------------------------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public List<BureauDto> getBureauByAssociation(Long associationId) {

        if (!securityUtils.isSuperAdmin()) {
            checkAdminOwnsAssociation(associationId);
        }

        return bureauRepository.findByAssociationId(associationId)
                .stream()
                .map(bureauMapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<BureauDto> getBureauActifByAssociation(Long associationId) {

        if (!securityUtils.isSuperAdmin()) {
            checkAdminOwnsAssociation(associationId);
        }

        return bureauRepository.findByAssociationIdAndActifTrue(associationId)
                .stream()
                .map(bureauMapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<BureauDto> getBureauByMembre(Long memberId) {

        MemberEntity member = memberRepository.findById(memberId)
                .orElseThrow(() -> new ResourceNotFoundException(MEMBER, memberId));

        // ✅ ADMIN et USER ne voient que leur association
        if (!securityUtils.isSuperAdmin()) {
            checkAdminOwnsAssociation(member.getAssociation().getId());
        }

        return bureauRepository.findByMemberId(memberId)
                .stream()
                .map(bureauMapper::toDto)
                .toList();
    }

    // -------------------------------------------------------------------------
    // Gestion du statut
    // -------------------------------------------------------------------------

    @Override
    public BureauDto cloturerBureau(Long id) {

        BureauEntity entity = bureauRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(BUREAU, id));

        if (!securityUtils.isSuperAdmin()) {
            checkAdminOwnsAssociation(entity.getAssociation().getId());
        }

        entity.setActif(false);
        entity.setDateFin(LocalDate.now());

        BureauEntity updated = bureauRepository.save(entity);
        log.info("Bureau clôturé - id: {}, dateFin: {}", updated.getId(), updated.getDateFin());
        return bureauMapper.toDto(updated);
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