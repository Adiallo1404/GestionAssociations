package gestionAssociations.services.impl;

import gestionAssociations.dto.MemberHistoryDto;
import gestionAssociations.dto.filter.MemberHistoryFilter;
import gestionAssociations.entity.AssociationEntity;
import gestionAssociations.entity.MemberEntity;
import gestionAssociations.entity.MemberHistoryEntity;
import gestionAssociations.entity.UserEntity;
import gestionAssociations.exception.ResourceNotFoundException;
import gestionAssociations.mapper.MemberHistoryMapper;
import gestionAssociations.repository.AssociationRepository;
import gestionAssociations.repository.MemberHistoryRepository;
import gestionAssociations.repository.MemberRepository;
import gestionAssociations.security.SecurityUtils;
import gestionAssociations.services.MemberHistoryService;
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
public class MemberHistoryServiceImpl implements MemberHistoryService {

    static final String HISTORY     = "MemberHistory";
    static final String MEMBER      = "Member";
    static final String ASSOCIATION = "Association";

    MemberHistoryRepository memberHistoryRepository;
    MemberRepository        memberRepository;
    AssociationRepository   associationRepository;
    MemberHistoryMapper     memberHistoryMapper;
    SecurityUtils           securityUtils;

    @Override
    public MemberHistoryDto createHistory(MemberHistoryDto dto) {

        // Admins can only create history entries within their own associations
        if (!securityUtils.isSuperAdmin()) {
            checkAdminOwnsAssociation(dto.getAssociationId());
        }

        MemberEntity      member      = getMemberOrThrow(dto.getMemberId());
        AssociationEntity association = getAssociationOrThrow(dto.getAssociationId());

        // Author is always set from the security context; never trusted from the request
        UserEntity modifiePar = securityUtils.getCurrentUser();

        MemberHistoryEntity entity = memberHistoryMapper.toEntity(dto);
        entity.setMember(member);
        entity.setAssociation(association);
        entity.setModifiePar(modifiePar);

        MemberHistoryEntity saved = memberHistoryRepository.save(entity);
        log.info("createHistory ok - id: {}, memberId: {}, associationId: {}, nouveauStatut: {}",
                saved.getId(), member.getId(), association.getId(), saved.getNouveauStatut());

        return memberHistoryMapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public MemberHistoryDto getHistoryById(Long id) {

        MemberHistoryEntity entity = getHistoryOrThrow(id);

        if (!securityUtils.isSuperAdmin()) {
            if (securityUtils.isUser()) {
                // Users can only view history entries related to their own member record
                checkUserOwnsHistory(entity);
            } else {
                // Admins can only view history entries from their own associations
                checkAdminOwnsAssociation(entity.getAssociation().getId());
            }
        }

        log.info("getHistoryById ok - id: {}", id);
        return memberHistoryMapper.toDto(entity);
    }

    @Override
    public void deleteHistory(Long id) {

        MemberHistoryEntity entity = getHistoryOrThrow(id);

        // Admins can only delete history entries within their own associations
        if (!securityUtils.isSuperAdmin()) {
            checkAdminOwnsAssociation(entity.getAssociation().getId());
        }

        memberHistoryRepository.delete(entity);
        log.info("deleteHistory ok - id: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<MemberHistoryDto> getHistoriesByFilters(MemberHistoryFilter filter, Pageable pageable) {

        if (!securityUtils.isSuperAdmin()) {
            UserEntity currentUser = securityUtils.getCurrentUser();

            if (securityUtils.isUser()) {
                // Users can only see history entries related to their own member record
                filter.setMemberId(currentUser.getId());
            } else {
                // Admins are scoped to all their associations; validate the requested one if provided
                if (filter.getAssociationId() != null) {
                    checkAdminOwnsAssociation(filter.getAssociationId());
                } else {
                    Set<Long> associationIds = currentUser.getUserAssociationRoles().stream()
                            .map(uar -> uar.getAssociation().getId())
                            .collect(Collectors.toSet());
                    filter.setAssociationIds(associationIds);
                }
            }
        }

        Page<MemberHistoryDto> page = memberHistoryRepository
                .findAllByFilters(filter, pageable)
                .map(memberHistoryMapper::toDto);

        log.info("getHistoriesByFilters ok - total: {}", page.getTotalElements());
        return page;
    }

    // Private helpers

    private void checkAdminOwnsAssociation(Long associationId) {
        if (!belongsToAssociation(associationId)) {
            throw new AccessDeniedException("Access denied: you do not belong to this association");
        }
    }

    private void checkUserOwnsHistory(MemberHistoryEntity history) {
        Long currentUserId = securityUtils.getCurrentUserId();
        if (history.getMember() == null
                || !history.getMember().getId().equals(currentUserId)) {
            throw new AccessDeniedException("Access denied: this history entry does not belong to you");
        }
    }

    private boolean belongsToAssociation(Long associationId) {
        return securityUtils.getCurrentUser().getUserAssociationRoles().stream()
                .anyMatch(uar -> uar.getAssociation().getId().equals(associationId));
    }

    private MemberHistoryEntity getHistoryOrThrow(Long id) {
        return memberHistoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(HISTORY, id));
    }

    private MemberEntity getMemberOrThrow(Long id) {
        return memberRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(MEMBER, id));
    }

    private AssociationEntity getAssociationOrThrow(Long id) {
        return associationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ASSOCIATION, id));
    }
}