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
import gestionAssociations.services.MemberHistoryService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MemberHistoryServiceImpl implements MemberHistoryService {

    static final String HISTORY = "MemberHistory";
    static final String MEMBER  = "Member";
    static final String ASSOCIATION = "Association";
    static final String USER = "User";

    MemberHistoryRepository memberHistoryRepository;
    MemberRepository memberRepository;
    AssociationRepository associationRepository;
    UserRepository userRepository;
    MemberHistoryMapper memberHistoryMapper;

    /* Création d'un historique */
    @Override
    public MemberHistoryDto createHistory(MemberHistoryDto dto) {

        // suggestion 1: Validation minimale
        if (dto.getMemberId() == null || dto.getAssociationId() == null || dto.getNouveauStatut() == null) {
            throw new IllegalArgumentException("MemberId, AssociationId, and NouveauStatut are required");
        }

        MemberEntity member = getMemberOrThrow(dto.getMemberId());
        AssociationEntity association = getAssociationOrThrow(dto.getAssociationId());
        UserEntity modifiePar = dto.getModifieParId() != null ? getUserOrThrow(dto.getModifieParId()) : null;

        MemberHistoryEntity entity = memberHistoryMapper.toEntity(dto);
        entity.setMember(member);
        entity.setAssociation(association);
        entity.setModifiePar(modifiePar);

        MemberHistoryEntity saved = memberHistoryRepository.save(entity);

        log.info("createHistory ok - id: {}, memberId: {}, associationId: {}, nouveauStatut: {}",
                saved.getId(), member.getId(), association.getId(), saved.getNouveauStatut());

        return memberHistoryMapper.toDto(saved);
    }

    /* Récupération d'un historique par id */
    @Override
    @Transactional(readOnly = true)
    public MemberHistoryDto getHistoryById(Long id) {
        MemberHistoryEntity entity = getHistoryOrThrow(id);
        log.info("getHistoryById ok - id: {}", id);
        return memberHistoryMapper.toDto(entity);
    }

    /* Suppression d'un historique */
    @Override
    public MemberHistoryDto deleteHistory(Long id) {
        MemberHistoryEntity entity = getHistoryOrThrow(id);
        MemberHistoryDto deletedDto = memberHistoryMapper.toDto(entity);
        memberHistoryRepository.delete(entity);
        log.info("deleteHistory ok - id: {}", id);
        return deletedDto;
    }

    /* Recherche paginée avec filtres */
    @Override
    @Transactional(readOnly = true)
    public Page<MemberHistoryDto> getHistoriesByFilters(Long memberId, Long associationId,
                                                        MemberHistoryEntity.StatutMembre nouveauStatut,
                                                        Long modifieParId, Pageable pageable) {

        Page<MemberHistoryEntity> entities = memberHistoryRepository
                .findAllByFilters(memberId, associationId, nouveauStatut, modifieParId, pageable);

        log.info("getHistoriesByFilters ok - memberId: {}, associationId: {}, nouveauStatut: {}, total: {}",
                memberId, associationId, nouveauStatut, entities.getTotalElements());

        return entities.map(memberHistoryMapper::toDto);
    }

    /* ───────────── helpers privés ───────────── */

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
