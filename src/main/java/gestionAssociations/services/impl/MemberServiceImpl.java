package gestionAssociations.services.impl;

import gestionAssociations.dto.MemberDto;
import gestionAssociations.dto.filter.MemberFilter;
import gestionAssociations.entity.AssociationEntity;
import gestionAssociations.entity.MemberEntity;
import gestionAssociations.exception.ResourceAlreadyExistException;
import gestionAssociations.exception.ResourceNotFoundException;
import gestionAssociations.mapper.MemberMapper;
import gestionAssociations.repository.AssociationRepository;
import gestionAssociations.repository.MemberRepository;
import gestionAssociations.services.MemberService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.MessageFormat;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MemberServiceImpl implements MemberService {

    static final String MEMBER_NOT_FOUND_MESSAGE = "Member not found with id: {0}";
    static final String MEMBER_EMAIL_ALREADY_EXISTS = "Member already exists with email: {0}";
    static final String ASSOCIATION = "Association";

    MemberRepository memberRepository;
    MemberMapper memberMapper;
    AssociationRepository associationRepository;

    @Override
    public MemberDto createMember(MemberDto memberDto) {
        memberRepository.findByEmail(memberDto.getEmail())
                .ifPresent(m -> {
                    throw new ResourceAlreadyExistException(
                            MessageFormat.format(MEMBER_EMAIL_ALREADY_EXISTS, memberDto.getEmail()));
                });

        // ✅ Charger l'association AVANT de construire l'entité
        AssociationEntity association = associationRepository
                .findById(memberDto.getAssociationId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        ASSOCIATION, memberDto.getAssociationId()));

        MemberEntity entity = memberMapper.toEntity(memberDto);
        entity.setAssociation(association);

        MemberEntity saved = memberRepository.save(entity);
        MemberDto result = memberMapper.toDto(saved);
        log.info("Membre créé - id: {}, email: {}", result.getId(), result.getEmail());
        return result;
    }

    @Override
    public MemberDto updateMember(Long id, MemberDto memberDto) {
        // ✅ Charger le membre AVEC son association (évite le problème LAZY)
        MemberEntity existing = memberRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        MessageFormat.format(MEMBER_NOT_FOUND_MESSAGE, id)));

        // Vérification unicité email si changement
        if (!existing.getEmail().equals(memberDto.getEmail())) {
            memberRepository.findByEmail(memberDto.getEmail())
                    .ifPresent(m -> {
                        throw new ResourceAlreadyExistException(
                                MessageFormat.format(MEMBER_EMAIL_ALREADY_EXISTS, memberDto.getEmail()));
                    });
        }

        // Mise à jour des champs simples
        existing.setFirstName(memberDto.getFirstName());
        existing.setLastName(memberDto.getLastName());
        existing.setEmail(memberDto.getEmail());
        existing.setPhone(memberDto.getPhone());
        existing.setAddress(memberDto.getAddress());
        existing.setPostalAddress(memberDto.getPostalAddress());
        existing.setMembershipDate(memberDto.getMembershipDate());

        // ✅ active : ne pas mettre null
        if (memberDto.getActive() != null) {
            existing.setActive(memberDto.getActive());
        }

        // ✅ TOUJOURS mettre à jour l'association (obligatoire nullable=false)
        if (memberDto.getAssociationId() != null) {
            AssociationEntity association = associationRepository
                    .findById(memberDto.getAssociationId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            ASSOCIATION, memberDto.getAssociationId()));
            existing.setAssociation(association);
        }
        // Si associationId est null mais association déjà en base → on garde l'existante (LAZY déjà chargé)

        MemberEntity updated = memberRepository.save(existing);
        MemberDto result = memberMapper.toDto(updated);

        log.info("Membre mis à jour - id: {}, email: {}", result.getId(), result.getEmail());
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public MemberDto getMemberById(Long id) {
        MemberEntity member = memberRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        MessageFormat.format(MEMBER_NOT_FOUND_MESSAGE, id)));

        MemberDto result = memberMapper.toDto(member);
        log.info("Récupération membre - id: {}, email: {}", result.getId(), result.getEmail());
        return result;
    }

    @Override
    public MemberDto deleteMember(Long id) {
        MemberEntity member = memberRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        MessageFormat.format(MEMBER_NOT_FOUND_MESSAGE, id)));

        memberRepository.delete(member);
        MemberDto result = memberMapper.toDto(member);
        log.info("Membre supprimé - id: {}, email: {}", result.getId(), result.getEmail());
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<MemberDto> getMembersByFilters(MemberFilter filter, Pageable pageable) {
        Page<MemberDto> page = memberRepository.findAllByFilters(filter, pageable)
                .map(memberMapper::toDto);

        log.info("Membres récupérés - total: {}", page.getTotalElements());
        return page;
    }
}