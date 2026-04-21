package gestionAssociations.services.impl;

import gestionAssociations.dto.UserAssociationRoleDto;
import gestionAssociations.entity.AssociationEntity;
import gestionAssociations.entity.RoleEntity;
import gestionAssociations.entity.UserAssociationRoleEntity;
import gestionAssociations.entity.UserEntity;
import gestionAssociations.exception.ResourceAlreadyExistException;
import gestionAssociations.exception.ResourceNotFoundException;
import gestionAssociations.mapper.UserAssociationRoleMapper;
import gestionAssociations.repository.AssociationRepository;
import gestionAssociations.repository.RoleRepository;
import gestionAssociations.repository.UserAssociationRoleRepository;
import gestionAssociations.repository.UserRepository;
import gestionAssociations.services.UserAssociationRoleService;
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
public class UserAssociationRoleServiceImpl implements UserAssociationRoleService {

    static final String USER_ASSOCIATION_ROLE = "UserAssociationRole";
    static final String USER = "User";
    static final String ASSOCIATION = "Association";
    static final String ROLE = "Role";

    final UserAssociationRoleRepository userAssociationRoleRepository;
    final AssociationRepository associationRepository;
    final UserRepository userRepository;
    final RoleRepository roleRepository;
    final UserAssociationRoleMapper userAssociationRoleMapper;

    /* Vérification qu'aucune affectation n'existe déjà pour cet utilisateur dans cette association */
    @Override
    public UserAssociationRoleDto assignRole(UserAssociationRoleDto dto) {

        if (userAssociationRoleRepository.existsByUserIdAndAssociationId(dto.getUserId(), dto.getAssociationId())) {
            throw new ResourceAlreadyExistException(
                    MessageFormat.format("Role already assigned for userId={0} and associationId={1}",
                            dto.getUserId(), dto.getAssociationId())
            );
        }

        /* Résolution des entités liées */
        UserEntity user = getUserOrThrow(dto.getUserId());
        AssociationEntity association = getAssociationOrThrow(dto.getAssociationId());
        RoleEntity role = getRoleOrThrow(dto.getRoleId());

        UserAssociationRoleEntity saved = userAssociationRoleRepository.save(
                UserAssociationRoleEntity.builder()
                        .user(user)
                        .association(association)
                        .role(role)
                        .build()
        );

        log.info("assignRole ok - id: {}, userId: {}, associationId: {}, roleId: {}",
                saved.getId(), user.getId(), association.getId(), role.getId());

        return userAssociationRoleMapper.toDto(saved);
    }

    /* Mise à jour du rôle uniquement — user et association ne changent pas */
    @Override
    public UserAssociationRoleDto updateRole(Long id, UserAssociationRoleDto dto) {

        /* Récupération de l'affectation existante */
        UserAssociationRoleEntity existing = getUserAssociationRoleOrThrow(id);

        RoleEntity newRole = getRoleOrThrow(dto.getRoleId());

        existing.setRole(newRole);
        UserAssociationRoleEntity updated = userAssociationRoleRepository.save(existing);

        log.info("updateRole ok - id: {}, newRoleId: {}", updated.getId(), newRole.getId());

        return userAssociationRoleMapper.toDto(updated);
    }

    /* Récupération de l'affectation par userId et associationId */
    @Override
    @Transactional(readOnly = true)
    public UserAssociationRoleDto getRoleByUserAndAssociation(Long userId, Long associationId) {

        UserAssociationRoleEntity entity = userAssociationRoleRepository
                .findByUserIdAndAssociationId(userId, associationId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        MessageFormat.format("Role not found for userId={0} and associationId={1}", userId, associationId)
                ));

        log.info("getRoleByUserAndAssociation ok - userId: {}, associationId: {}", userId, associationId);

        return userAssociationRoleMapper.toDto(entity);
    }

    /* Recherche paginée avec les filtres dynamiques QueryDSL */
    @Override
    @Transactional(readOnly = true)
    public Page<UserAssociationRoleDto> getRolesByFilters(Long userId, Long associationId, Long roleId, Pageable pageable) {

        Page<UserAssociationRoleDto> dtos = userAssociationRoleRepository
                .findAllByFilters(userId, associationId, roleId, pageable)
                .map(userAssociationRoleMapper::toDto);

        log.info("getRolesByFilters ok - userId: {}, associationId: {}, roleId: {}, total: {}",
                userId, associationId, roleId, dtos.getTotalElements());

        return dtos;
    }

    /* Récupération de l'affectation avant suppression pour la retourner */
    @Override
    public UserAssociationRoleDto removeRole(Long id) {

        UserAssociationRoleEntity entity = getUserAssociationRoleOrThrow(id);

        UserAssociationRoleDto deletedDto = userAssociationRoleMapper.toDto(entity);

        /* Suppression de l'affectation */
        userAssociationRoleRepository.delete(entity);

        log.info("removeRole ok - id: {}", id);

        return deletedDto;
    }

    private UserEntity getUserOrThrow(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(USER, id));
    }

    private AssociationEntity getAssociationOrThrow(Long id) {
        return associationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ASSOCIATION, id));
    }

    private RoleEntity getRoleOrThrow(Long id) {
        return roleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ROLE, id));
    }

    private UserAssociationRoleEntity getUserAssociationRoleOrThrow(Long id) {
        return userAssociationRoleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(USER_ASSOCIATION_ROLE, id));
    }
}