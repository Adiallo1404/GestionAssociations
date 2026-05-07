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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.MessageFormat;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MemberServiceImpl implements MemberService {

    static final String MEMBER_NOT_FOUND_MESSAGE    = "Member not found with id: {0}";
    static final String MEMBER_EMAIL_ALREADY_EXISTS = "Member already exists with email: {0}";
    static final String ASSOCIATION                 = "Association";

    MemberRepository      memberRepository;
    MemberMapper          memberMapper;
    AssociationRepository associationRepository;
    SecurityUtils         securityUtils;

    @Override
    public MemberDto createMember(MemberDto memberDto) {

        // ✅ ADMIN ne peut créer que dans ses associations
        if (!securityUtils.isSuperAdmin()) {
            checkAdminOwnsAssociation(memberDto.getAssociationId());
        }

        // ✅ Validation email et téléphone
        ValidationUtils.validateEmail(memberDto.getEmail());
        ValidationUtils.validatePhone(memberDto.getPhone());

        memberRepository.findByEmail(memberDto.getEmail())
                .ifPresent(m -> {
                    throw new ResourceAlreadyExistException(
                            MessageFormat.format(MEMBER_EMAIL_ALREADY_EXISTS, memberDto.getEmail()));
                });

        AssociationEntity association = associationRepository
                .findById(memberDto.getAssociationId())
                .orElseThrow(() -> new ResourceNotFoundException(ASSOCIATION, memberDto.getAssociationId()));

        MemberEntity entity = memberMapper.toEntity(memberDto);
        entity.setAssociation(association);

        MemberEntity saved = memberRepository.save(entity);
        MemberDto result = memberMapper.toDto(saved);
        log.info("Membre créé - id: {}, email: {}", result.getId(), result.getEmail());
        return result;
    }

    @Override
    public MemberDto updateMember(Long id, MemberDto memberDto) {

        MemberEntity existing = memberRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        MessageFormat.format(MEMBER_NOT_FOUND_MESSAGE, id)));

        // ✅ ADMIN ne peut modifier que les membres de ses associations
        if (!securityUtils.isSuperAdmin()) {
            checkAdminOwnsAssociation(existing.getAssociation().getId());
        }

        // ✅ Validation email si changement
        if (!existing.getEmail().equals(memberDto.getEmail())) {
            ValidationUtils.validateEmail(memberDto.getEmail());
            memberRepository.findByEmail(memberDto.getEmail())
                    .ifPresent(m -> {
                        throw new ResourceAlreadyExistException(
                                MessageFormat.format(MEMBER_EMAIL_ALREADY_EXISTS, memberDto.getEmail()));
                    });
        }

        // ✅ Validation téléphone
        ValidationUtils.validatePhone(memberDto.getPhone());

        existing.setFirstName(memberDto.getFirstName());
        existing.setLastName(memberDto.getLastName());
        existing.setEmail(memberDto.getEmail());
        existing.setPhone(memberDto.getPhone());
        existing.setAddress(memberDto.getAddress());
        existing.setPostalAddress(memberDto.getPostalAddress());
        existing.setMembershipDate(memberDto.getMembershipDate());

        if (memberDto.getActive() != null) {
            existing.setActive(memberDto.getActive());
        }

        if (memberDto.getAssociationId() != null) {
            AssociationEntity association = associationRepository
                    .findById(memberDto.getAssociationId())
                    .orElseThrow(() -> new ResourceNotFoundException(ASSOCIATION, memberDto.getAssociationId()));
            existing.setAssociation(association);
        }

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

        // ✅ ADMIN et USER ne voient que les membres de leurs associations
        if (!securityUtils.isSuperAdmin()) {
            checkAdminOwnsAssociation(member.getAssociation().getId());
        }

        MemberDto result = memberMapper.toDto(member);
        log.info("Récupération membre - id: {}", result.getId());
        return result;
    }

    @Override
    public MemberDto deleteMember(Long id) {

        MemberEntity member = memberRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        MessageFormat.format(MEMBER_NOT_FOUND_MESSAGE, id)));

        // ✅ ADMIN ne peut supprimer que dans ses associations
        if (!securityUtils.isSuperAdmin()) {
            checkAdminOwnsAssociation(member.getAssociation().getId());
        }

        memberRepository.delete(member);
        MemberDto result = memberMapper.toDto(member);
        log.info("Membre supprimé - id: {}", result.getId());
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<MemberDto> getMembersByFilters(MemberFilter filter, Pageable pageable) {

        // ✅ ADMIN et USER ne voient que les membres de leurs associations
        if (!securityUtils.isSuperAdmin()) {
            UserEntity currentUser = securityUtils.getCurrentUser();
            Set<Long> associationIds = currentUser.getUserAssociationRoles().stream()
                    .map(uar -> uar.getAssociation().getId())
                    .collect(Collectors.toSet());
            filter.setAssociationIds(associationIds);
        }

        Page<MemberDto> page = memberRepository.findAllByFilters(filter, pageable)
                .map(memberMapper::toDto);

        log.info("Membres récupérés - total: {}", page.getTotalElements());
        return page;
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