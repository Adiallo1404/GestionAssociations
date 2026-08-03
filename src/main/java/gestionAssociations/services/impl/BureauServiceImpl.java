package gestionAssociations.services.impl;

import gestionAssociations.dto.BureauDto;
import gestionAssociations.entity.AssociationEntity;
import gestionAssociations.entity.BureauEntity;
import gestionAssociations.entity.MemberEntity;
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
import org.springframework.security.access.AccessDeniedException;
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

    @Override
    public BureauDto createBureau(BureauDto bureauDto) {

        // Only ADMIN of the association or SUPER_ADMIN can create a bureau entry
        if (!securityUtils.isSuperAdmin()) {
            checkAdminOwnsAssociation(bureauDto.getAssociationId());
        }

        // Ensure the member does not already hold an active position in this association
        if (bureauRepository.existsByAssociationIdAndMemberIdAndActifTrue(
                bureauDto.getAssociationId(), bureauDto.getMemberId())) {
            throw new IllegalStateException(
                    "This member already holds an active position in this association");
        }

        AssociationEntity association = associationRepository
                .findById(bureauDto.getAssociationId())
                .orElseThrow(() -> new ResourceNotFoundException(ASSOCIATION, bureauDto.getAssociationId()));

        MemberEntity member = memberRepository
                .findById(bureauDto.getMemberId())
                .orElseThrow(() -> new ResourceNotFoundException(MEMBER, bureauDto.getMemberId()));

        // Prevent assigning a member from a different association to this bureau entry
        if (!member.getAssociation().getId().equals(association.getId())) {
            throw new IllegalArgumentException(
                    "The member must belong to the same association as the bureau entry");
        }

        BureauEntity entity = bureauMapper.toEntity(bureauDto);
        entity.setAssociation(association);
        entity.setMember(member);

        BureauEntity saved = bureauRepository.save(entity);
        log.info("createBureau ok - id: {}, poste: {}", saved.getId(), saved.getPoste());
        return bureauMapper.toDto(saved);
    }

    @Override
    public BureauDto updateBureau(Long id, BureauDto bureauDto) {

        BureauEntity existing = bureauRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(BUREAU, id));

        // Only ADMIN of the association or SUPER_ADMIN can update a bureau entry
        if (!securityUtils.isSuperAdmin()) {
            checkAdminOwnsAssociation(existing.getAssociation().getId());
        }

        bureauMapper.updateEntity(bureauDto, existing);

        // Reassign member if a new one is provided
        if (bureauDto.getMemberId() != null &&
                !bureauDto.getMemberId().equals(existing.getMember().getId())) {
            MemberEntity member = memberRepository
                    .findById(bureauDto.getMemberId())
                    .orElseThrow(() -> new ResourceNotFoundException(MEMBER, bureauDto.getMemberId()));

            // Prevent assigning a member from a different association to this bureau entry
            if (!member.getAssociation().getId().equals(existing.getAssociation().getId())) {
                throw new IllegalArgumentException(
                        "The member must belong to the same association as the bureau entry");
            }

            existing.setMember(member);
        }

        BureauEntity updated = bureauRepository.save(existing);
        log.info("updateBureau ok - id: {}", updated.getId());
        return bureauMapper.toDto(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public BureauDto getBureauById(Long id) {

        BureauEntity entity = bureauRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(BUREAU, id));

        // ADMIN and USER can only view bureau entries from their own associations
        if (!securityUtils.isSuperAdmin()) {
            checkAdminOwnsAssociation(entity.getAssociation().getId());
        }

        log.info("getBureauById ok - id: {}", id);
        return bureauMapper.toDto(entity);
    }

    @Override
    public void deleteBureau(Long id) {

        BureauEntity entity = bureauRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(BUREAU, id));

        // Only ADMIN of the association or SUPER_ADMIN can delete a bureau entry
        if (!securityUtils.isSuperAdmin()) {
            checkAdminOwnsAssociation(entity.getAssociation().getId());
        }

        bureauRepository.delete(entity);
        log.info("deleteBureau ok - id: {}", id);
    }

    // Read operations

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

        // ADMIN and USER can only view bureau entries from their own associations
        if (!securityUtils.isSuperAdmin()) {
            checkAdminOwnsAssociation(member.getAssociation().getId());
        }

        return bureauRepository.findByMemberId(memberId)
                .stream()
                .map(bureauMapper::toDto)
                .toList();
    }

    // Status management

    @Override
    public BureauDto closeBureau(Long id) {

        BureauEntity entity = bureauRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(BUREAU, id));

        // Only ADMIN of the association or SUPER_ADMIN can close a bureau entry
        if (!securityUtils.isSuperAdmin()) {
            checkAdminOwnsAssociation(entity.getAssociation().getId());
        }

        entity.setActif(false);
        entity.setDateFin(LocalDate.now());

        BureauEntity updated = bureauRepository.save(entity);
        log.info("closeBureau ok - id: {}, dateFin: {}", updated.getId(), updated.getDateFin());
        return bureauMapper.toDto(updated);
    }

    // Private helper

    private void checkAdminOwnsAssociation(Long associationId) {
        if (!associationRepository.existsByIdAndUserAssociationRolesUserId(
                associationId, securityUtils.getCurrentUser().getId())) {
            throw new AccessDeniedException("Access denied: you do not belong to this association");
        }
    }
}