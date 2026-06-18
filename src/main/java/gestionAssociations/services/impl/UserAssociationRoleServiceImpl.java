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
    static final String USER                  = "User";
    static final String ASSOCIATION           = "Association";
    static final String ROLE                  = "Role";

    UserAssociationRoleRepository userAssociationRoleRepository;
    AssociationRepository         associationRepository;
    UserRepository                userRepository;
    RoleRepository                roleRepository;
    UserAssociationRoleMapper     userAssociationRoleMapper;

    @Override
    public UserAssociationRoleDto assignRole(UserAssociationRoleDto dto) {

        // Prevent duplicate assignments for the same user and association
        if (userAssociationRoleRepository.existsByUserIdAndAssociationId(dto.getUserId(), dto.getAssociationId())) {
            throw new ResourceAlreadyExistException(
                    MessageFormat.format("Role already assigned for userId={0} and associationId={1}",
                            dto.getUserId(), dto.getAssociationId())
            );
        }

        UserEntity        user        = getUserOrThrow(dto.getUserId());
        AssociationEntity association = getAssociationOrThrow(dto.getAssociationId());
        RoleEntity        role        = getRoleOrThrow(dto.getRoleId());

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

    @Override
    public UserAssociationRoleDto updateRole(Long id, UserAssociationRoleDto dto) {

        UserAssociationRoleEntity existing = getUserAssociationRoleOrThrow(id);
        RoleEntity newRole = getRoleOrThrow(dto.getRoleId());

        // Only the role can be changed — user and association are immutable after assignment
        existing.setRole(newRole);
        UserAssociationRoleEntity updated = userAssociationRoleRepository.save(existing);

        log.info("updateRole ok - id: {}, newRoleId: {}", updated.getId(), newRole.getId());
        return userAssociationRoleMapper.toDto(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public UserAssociationRoleDto getRoleByUserAndAssociation(Long userId, Long associationId) {

        UserAssociationRoleEntity entity = userAssociationRoleRepository
                .findByUserIdAndAssociationId(userId, associationId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        MessageFormat.format("Role not found for userId={0} and associationId={1}",
                                userId, associationId)
                ));

        log.info("getRoleByUserAndAssociation ok - userId: {}, associationId: {}", userId, associationId);
        return userAssociationRoleMapper.toDto(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UserAssociationRoleDto> getRolesByFilters(Long userId, Long associationId, Long roleId,
                                                          Pageable pageable) {

        Page<UserAssociationRoleDto> page = userAssociationRoleRepository
                .findAllByFilters(userId, associationId, roleId, pageable)
                .map(userAssociationRoleMapper::toDto);

        log.info("getRolesByFilters ok - total: {}", page.getTotalElements());
        return page;
    }

    @Override
    public void removeRole(Long id) {

        UserAssociationRoleEntity entity = getUserAssociationRoleOrThrow(id);
        userAssociationRoleRepository.delete(entity);
        log.info("removeRole ok - id: {}", id);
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