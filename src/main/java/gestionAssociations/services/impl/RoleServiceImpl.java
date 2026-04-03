package gestionAssociations.services.impl;

import gestionAssociations.dto.RoleDto;
import gestionAssociations.entity.RoleEntity;
import gestionAssociations.enums.Permission;
import gestionAssociations.exception.ResourceAlreadyExistException;
import gestionAssociations.exception.ResourceNotFoundException;
import gestionAssociations.mapper.RoleMapper;
import gestionAssociations.repository.RoleRepository;
import gestionAssociations.services.RoleService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RoleServiceImpl implements RoleService {

    static final String ROLE = "Role";

    final RoleRepository roleRepository;
    final RoleMapper roleMapper;

    // Création d’un rôle
    @Override
    public RoleDto createRole(RoleDto roleDto) {
        if (roleDto.getName() == null || roleDto.getName().isBlank()) {
            throw new IllegalArgumentException("Le nom du rôle est obligatoire");
        }

        if (roleRepository.existsByName(roleDto.getName())) {
            throw new ResourceAlreadyExistException(ROLE, roleDto.getName());
        }

        RoleEntity entity = roleMapper.toEntity(roleDto);
        RoleEntity saved = roleRepository.save(entity);

        log.info("createRole ok - id: {}, name: {}", saved.getId(), saved.getName());
        return roleMapper.toDto(saved);
    }

    // Mise à jour d’un rôle
    @Override
    public RoleDto updateRole(RoleDto roleDto) {
        RoleEntity existing = getRoleOrThrowById(roleDto.getId());

        if (roleDto.getName() != null && !roleDto.getName().isBlank()) existing.setName(roleDto.getName());
        if (roleDto.getDescription() != null) existing.setDescription(roleDto.getDescription());
        if (roleDto.getExternalReference() != null) existing.setExternalReference(roleDto.getExternalReference());
        if (roleDto.getPermissions() != null) existing.setPermissions(new ArrayList<>(roleDto.getPermissions()));

        RoleEntity updated = roleRepository.save(existing);
        log.info("updateRole ok - id: {}, name: {}", updated.getId(), updated.getName());
        return roleMapper.toDto(updated);
    }

    // Récupération par ID
    @Override
    @Transactional(readOnly = true)
    public RoleDto getRoleById(Long id) {
        RoleEntity entity = getRoleOrThrowById(id);
        return roleMapper.toDto(entity);
    }

    // Récupération par nom
    @Override
    @Transactional(readOnly = true)
    public RoleDto getRoleByName(String name) {
        RoleEntity entity = roleRepository.findByName(name)
                .orElseThrow(() -> new ResourceNotFoundException("Role", name));
        return roleMapper.toDto(entity);
    }

    // Pagination + filtre par nom
    @Override
    @Transactional(readOnly = true)
    public Page<RoleDto> getRoles(String name, Pageable pageable) {
        Page<RoleEntity> page = roleRepository.findAllByFilters(name, pageable);
        return page.map(roleMapper::toDto);
    }

    // Suppression d’un rôle
    @Override
    public RoleDto deleteRole(Long id) {
        RoleEntity entity = getRoleOrThrowById(id);
        RoleDto dto = roleMapper.toDto(entity);
        roleRepository.delete(entity);
        log.info("deleteRole ok - id: {}, name: {}", id, entity.getName());
        return dto;
    }

    // Ajout d’une permission
    @Override
    public RoleDto addPermission(String roleName, Permission permission) {
        RoleEntity role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new ResourceNotFoundException("Role", roleName));

        if (!role.getPermissions().contains(permission)) {
            role.getPermissions().add(permission);
            roleRepository.save(role);
        }

        log.info("addPermission ok - role: {}, permission: {}", roleName, permission);
        return roleMapper.toDto(role);
    }

    // Suppression d’une permission
    @Override
    public RoleDto removePermission(String roleName, Permission permission) {
        RoleEntity role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new ResourceNotFoundException("Role", roleName));

        if (role.getPermissions().contains(permission)) {
            role.getPermissions().remove(permission);
            roleRepository.save(role);
        }

        log.info("removePermission ok - role: {}, permission: {}", roleName, permission);
        return roleMapper.toDto(role);
    }

    //  Liste des permissions d’un rôle
    @Override
    public List<Permission> getPermissions(String roleName) {
        RoleEntity role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new ResourceNotFoundException("Role", roleName));
        return new ArrayList<>(role.getPermissions());
    }

    // Helper privé
    private RoleEntity getRoleOrThrowById(Long id) {
        return roleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Role", id));
    }
}
