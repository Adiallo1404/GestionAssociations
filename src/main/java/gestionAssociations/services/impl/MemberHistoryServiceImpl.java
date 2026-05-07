package gestionAssociations.services.impl;

import gestionAssociations.dto.MemberHistoryDto;
import gestionAssociations.entity.AssociationEntity;
import gestionAssociations.entity.MemberEntity;
import gestionAssociations.entity.MemberHistoryEntity;
import gestionAssociations.entity.UserEntity;
import gestionAssociations.exception.ResourceNotFoundException;
import gestionAssociations.mapper.MemberHistoryMapper;
import gestionAssociations.repository.AssociationRepository;
import gestionAssociations.repository.MemberHistoryRepository;
import gestionAssociations.repository.MemberRepository;
import gestionAssociations.repository.UserRepository;
import gestionAssociations.security.SecurityUtils;
import gestionAssociations.services.MemberHistoryService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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
    static final String USER        = "User";

    MemberHistoryRepository memberHistoryRepository;
    MemberRepository        memberRepository;
    AssociationRepository   associationRepository;
    UserRepository          userRepository;
    MemberHistoryMapper     memberHistoryMapper;
    SecurityUtils           securityUtils; // ✅ AJOUTÉ

    @Override
    public MemberHistoryDto createHistory(MemberHistoryDto dto) {

        if (dto.getMemberId() == null || dto.getAssociationId() == null || dto.getNouveauStatut() == null) {
            throw new IllegalArgumentException("MemberId, AssociationId, and NouveauStatut are required");
        }

        // ✅ ADMIN ne peut créer que dans ses associations
        if (!securityUtils.isSuperAdmin()) {
            checkAdminOwnsAssociation(dto.getAssociationId());
        }

        MemberEntity      member      = getMemberOrThrow(dto.getMemberId());
        AssociationEntity association = getAssociationOrThrow(dto.getAssociationId());
        UserEntity        modifiePar  = dto.getModifieParId() != null ? getUserOrThrow(dto.getModifieParId()) : null;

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

        // ✅ USER ne voit que son propre historique
        if (!securityUtils.isSuperAdmin()) {
            if (securityUtils.isUser()) {
                checkUserOwnsHistory(entity);
            } else {
                checkAdminOwnsAssociation(entity.getAssociation().getId());
            }
        }

        log.info("getHistoryById ok - id: {}", id);
        return memberHistoryMapper.toDto(entity);
    }

    @Override
    public MemberHistoryDto deleteHistory(Long id) {

        MemberHistoryEntity entity = getHistoryOrThrow(id);

        // ✅ ADMIN ne peut supprimer que dans ses associations
        if (!securityUtils.isSuperAdmin()) {
            checkAdminOwnsAssociation(entity.getAssociation().getId());
        }

        MemberHistoryDto deletedDto = memberHistoryMapper.toDto(entity);
        memberHistoryRepository.delete(entity);
        log.info("deleteHistory ok - id: {}", id);
        return deletedDto;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<MemberHistoryDto> getHistoriesByFilters(Long memberId, Long associationId,
                                                        MemberHistoryEntity.StatutMembre nouveauStatut,
                                                        Long modifieParId, Pageable pageable) {
        Long filteredMemberId      = memberId;
        Long filteredAssociationId = associationId;

        if (!securityUtils.isSuperAdmin()) {
            UserEntity currentUser = securityUtils.getCurrentUser();

            if (securityUtils.isUser()) {
                // ✅ USER ne voit que son propre historique
                filteredMemberId = currentUser.getId();
            } else {
                // ✅ ADMIN ne voit que les historiques de ses associations
                if (filteredAssociationId != null) {
                    checkAdminOwnsAssociation(filteredAssociationId);
                } else {
                    Set<Long> associationIds = currentUser.getUserAssociationRoles().stream()
                            .map(uar -> uar.getAssociation().getId())
                            .collect(Collectors.toSet());
                    // Prend la première association si pas de filtre
                    filteredAssociationId = associationIds.stream().findFirst().orElse(null);
                }
            }
        }

        Page<MemberHistoryEntity> entities = memberHistoryRepository
                .findAllByFilters(filteredMemberId, filteredAssociationId,
                        nouveauStatut, modifieParId, pageable);

        log.info("getHistoriesByFilters ok - memberId: {}, associationId: {}, total: {}",
                filteredMemberId, filteredAssociationId, entities.getTotalElements());

        return entities.map(memberHistoryMapper::toDto);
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

    private void checkUserOwnsHistory(MemberHistoryEntity history) {
        Long currentUserId = securityUtils.getCurrentUserId();
        if (history.getMember() == null
                || !history.getMember().getId().equals(currentUserId)) {
            throw new SecurityException("Accès refusé : ce n'est pas votre historique");
        }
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

    private UserEntity getUserOrThrow(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(USER, id));
    }
}