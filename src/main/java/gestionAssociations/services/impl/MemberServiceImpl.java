package gestionAssociations.services.impl;

import gestionAssociations.dto.MemberDto;
import gestionAssociations.dto.filter.MemberFilter;
import gestionAssociations.entity.AssociationEntity;
import gestionAssociations.entity.MemberEntity;
import gestionAssociations.entity.UserEntity;
import gestionAssociations.exception.ResourceAlreadyExistException;
import gestionAssociations.exception.ResourceNotFoundException;
import gestionAssociations.mapper.MemberMapper;
import gestionAssociations.repository.AssociationRepository;
import gestionAssociations.repository.MemberRepository;
import gestionAssociations.security.SecurityUtils;
import gestionAssociations.services.MemberService;
import gestionAssociations.utils.ValidationUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MemberServiceImpl implements MemberService {

    static final String MEMBER      = "Member";
    static final String ASSOCIATION = "Association";

    MemberRepository      memberRepository;
    MemberMapper          memberMapper;
    AssociationRepository associationRepository;
    SecurityUtils         securityUtils;

    @Override
    public MemberDto createMember(MemberDto dto) {

        // Admins can only create members within their own associations
        if (!securityUtils.isSuperAdmin()) {
            checkAdminOwnsAssociation(dto.getAssociationId());
        }

        ValidationUtils.validateEmail(dto.getEmail());
        ValidationUtils.validatePhone(dto.getPhone());

        if (memberRepository.findByEmail(dto.getEmail()).isPresent()) {
            throw new ResourceAlreadyExistException(MEMBER, dto.getEmail());
        }

        AssociationEntity association = associationRepository
                .findById(dto.getAssociationId())
                .orElseThrow(() -> new ResourceNotFoundException(ASSOCIATION, dto.getAssociationId()));

        MemberEntity entity = memberMapper.toEntity(dto);
        entity.setAssociation(association);

        MemberEntity saved = memberRepository.save(entity);
        log.info("createMember ok - id: {}, email: {}", saved.getId(), saved.getEmail());
        return memberMapper.toDto(saved);
    }

    @Override
    public MemberDto updateMember(Long id, MemberDto dto) {

        MemberEntity existing = memberRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(MEMBER, id));

        // Admins can only update members within their own associations
        if (!securityUtils.isSuperAdmin()) {
            checkAdminOwnsAssociation(existing.getAssociation().getId());
        }

        // Validate and check email uniqueness only if it has changed
        if (!existing.getEmail().equals(dto.getEmail())) {
            ValidationUtils.validateEmail(dto.getEmail());
            if (memberRepository.findByEmail(dto.getEmail()).isPresent()) {
                throw new ResourceAlreadyExistException(MEMBER, dto.getEmail());
            }
        }

        ValidationUtils.validatePhone(dto.getPhone());

        // Delegate field mapping to the mapper to avoid manual setter chains
        memberMapper.updateEntity(dto, existing);

        // Association can be reassigned by super admin only
        if (dto.getAssociationId() != null && securityUtils.isSuperAdmin()) {
            AssociationEntity association = associationRepository
                    .findById(dto.getAssociationId())
                    .orElseThrow(() -> new ResourceNotFoundException(ASSOCIATION, dto.getAssociationId()));
            existing.setAssociation(association);
        }

        MemberEntity updated = memberRepository.save(existing);
        log.info("updateMember ok - id: {}, email: {}", updated.getId(), updated.getEmail());
        return memberMapper.toDto(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public MemberDto getMemberById(Long id) {

        MemberEntity member = memberRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(MEMBER, id));

        // Admins and users can only view members from their own associations
        if (!securityUtils.isSuperAdmin()) {
            checkUserBelongsToAssociation(member.getAssociation().getId());
        }

        log.info("getMemberById ok - id: {}", id);
        return memberMapper.toDto(member);
    }

    @Override
    @Transactional(readOnly = true)
    public MemberDto getMemberByEmail(String email) {

        ValidationUtils.validateEmail(email);

        MemberEntity member = memberRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException(MEMBER, email));

        // Admins and users can only view members from their own associations
        if (!securityUtils.isSuperAdmin()) {
            checkUserBelongsToAssociation(member.getAssociation().getId());
        }

        log.info("getMemberByEmail ok - email: {}", email);
        return memberMapper.toDto(member);
    }

    @Override
    public void deleteMember(Long id) {

        MemberEntity member = memberRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(MEMBER, id));

        // Admins can only delete members within their own associations
        if (!securityUtils.isSuperAdmin()) {
            checkAdminOwnsAssociation(member.getAssociation().getId());
        }

        memberRepository.delete(member);
        log.info("deleteMember ok - id: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<MemberDto> getMembersByFilters(MemberFilter filter, Pageable pageable) {

        // Restrict results to the current user's associations
        if (!securityUtils.isSuperAdmin()) {
            Set<Long> associationIds = getCurrentUserAssociationIds();
            filter.setAssociationIds(associationIds);
        }

        Page<MemberDto> page = memberRepository
                .findAllByFilters(filter, pageable)
                .map(memberMapper::toDto);

        log.info("getMembersByFilters ok - total: {}", page.getTotalElements());
        return page;
    }

    // Private helpers

    // Verifies that the current admin belongs to the given association (write access)
    private void checkAdminOwnsAssociation(Long associationId) {
        if (!belongsToAssociation(associationId)) {
            throw new AccessDeniedException("Access denied: you do not belong to this association");
        }
    }

    // Verifies that the current user belongs to the given association (read access)
    private void checkUserBelongsToAssociation(Long associationId) {
        if (!belongsToAssociation(associationId)) {
            throw new AccessDeniedException("Access denied: you do not belong to this association");
        }
    }

    private boolean belongsToAssociation(Long associationId) {
        return securityUtils.getCurrentUser().getUserAssociationRoles().stream()
                .anyMatch(uar -> uar.getAssociation().getId().equals(associationId));
    }

    private Set<Long> getCurrentUserAssociationIds() {
        return securityUtils.getCurrentUser().getUserAssociationRoles().stream()
                .map(uar -> uar.getAssociation().getId())
                .collect(Collectors.toSet());
    }
}