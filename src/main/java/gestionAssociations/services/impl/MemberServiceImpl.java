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
import lombok.experimental.FieldDefaults;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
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

    final MemberRepository memberRepository;
    final MemberMapper memberMapper;
    final AssociationRepository associationRepository;

    // Crée un nouveau membre après vérification de l'unicité de l'email
    @Override
    public MemberDto createMember(MemberDto memberDto) {
        // Vérification email unique
        memberRepository.findByEmail(memberDto.getEmail())
                .ifPresent(m -> {
                    throw new ResourceAlreadyExistException(
                            MessageFormat.format(MEMBER_EMAIL_ALREADY_EXISTS, memberDto.getEmail()));
                });

        MemberEntity entity = memberMapper.toEntity(memberDto);

        // Rattacher l'association ← ajout
        AssociationEntity association = associationRepository
                .findById(memberDto.getAssociationId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        ASSOCIATION, memberDto.getAssociationId()));
        entity.setAssociation(association);

        MemberEntity saved = memberRepository.save(entity);
        MemberDto result = memberMapper.toDto(saved);
        log.info("Membre créé avec succès - id: {}, email: {}", result.getId(), result.getEmail());
        return result;
    }

    // Met à jour les informations d'un membre existant avec contrôle d'unicité de l'email
    @Override
    public MemberDto updateMember(Long id, MemberDto memberDto) {
        // Récupération du membre existant
        MemberEntity existing = memberRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        MessageFormat.format(MEMBER_NOT_FOUND_MESSAGE, id)));

        // Vérification email unique si changement
        if (!existing.getEmail().equals(memberDto.getEmail())) {
            memberRepository.findByEmail(memberDto.getEmail())
                    .ifPresent(m -> {
                        throw new ResourceAlreadyExistException(
                                MessageFormat.format(MEMBER_EMAIL_ALREADY_EXISTS, memberDto.getEmail()));
                    });
        }

        // Mise à jour des champs
        existing.setFirstName(memberDto.getFirstName());
        existing.setLastName(memberDto.getLastName());
        existing.setEmail(memberDto.getEmail());
        existing.setPhone(memberDto.getPhone());
        existing.setAddress(memberDto.getAddress());
        existing.setPostalAddress(memberDto.getPostalAddress());
        existing.setActive(memberDto.getActive());
        existing.setMembershipDate(memberDto.getMembershipDate());

        MemberEntity updated = memberRepository.save(existing);
        MemberDto result = memberMapper.toDto(updated);

        log.info("Membre mis à jour avec succès - id: {}, email: {}", result.getId(), result.getEmail());
        return result;
    }

    // Récupère un membre par son identifiant
    @Override
    @Transactional(readOnly = true)
    public MemberDto getMemberById(Long id) {
        MemberEntity member = memberRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        MessageFormat.format(MEMBER_NOT_FOUND_MESSAGE, id)));

        MemberDto result = memberMapper.toDto(member);
        log.info("Récupération du membre - id: {}, email: {}", result.getId(), result.getEmail());
        return result;
    }

    // Supprime un membre existant par son identifiant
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

    // Récupère la liste des membres selon des critères de filtrage avec pagination
    @Override
    @Transactional(readOnly = true)
    public Page<MemberDto> getMembersByFilters(MemberFilter filter, Pageable pageable) {
        Page<MemberDto> page = memberRepository.findAllByFilters(filter, pageable)
                .map(memberMapper::toDto);

        log.info("Récupération membres avec filtres - total: {}", page.getTotalElements());
        return page;
    }
}
