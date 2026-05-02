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

    RoleRepository roleRepository;
    RoleMapper roleMapper;

    // CREATE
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

        log.info("createRole ok - id: {}", saved.getId());
        return roleMapper.toDto(saved);
    }

    // UPDATE
    @Override
    public RoleDto updateRole(Long id, RoleDto roleDto) {

        RoleEntity existing = getRoleOrThrowById(id);

        if (roleDto.getName() != null && !roleDto.getName().isBlank()) {
            existing.setName(roleDto.getName());
        }

        if (roleDto.getDescription() != null) {
            existing.setDescription(roleDto.getDescription());
        }

        if (roleDto.getExternalReference() != null) {
            existing.setExternalReference(roleDto.getExternalReference());
        }

        if (roleDto.getPermissions() != null) {
            existing.getPermissions().clear();
            existing.getPermissions().addAll(roleDto.getPermissions());
        }

        RoleEntity updated = roleRepository.save(existing);

        log.info("updateRole ok - id: {}", updated.getId());
        return roleMapper.toDto(updated);
    }

    // GET BY ID
    @Override
    @Transactional(readOnly = true)
    public RoleDto getRoleById(Long id) {
        return roleMapper.toDto(getRoleOrThrowById(id));
    }

    // GET BY NAME
    @Override
    @Transactional(readOnly = true)
    public RoleDto getRoleByName(String name) {
        RoleEntity entity = roleRepository.findByName(name)
                .orElseThrow(() -> new ResourceNotFoundException(ROLE, name));

        return roleMapper.toDto(entity);
    }

    // LIST
    @Override
    @Transactional(readOnly = true)
    public Page<RoleDto> getRoles(String name, Pageable pageable) {
        return roleRepository.findAllByFilters(name, pageable)
                .map(roleMapper::toDto);
    }

    // DELETE
    @Override
    public void deleteRole(Long id) {
        RoleEntity entity = getRoleOrThrowById(id);
        roleRepository.delete(entity);

        log.info("deleteRole ok - id: {}", id);
    }

    // ADD PERMISSION (SAFE)
    @Override
    public RoleDto addPermission(Long roleId, Permission permission) {

        RoleEntity role = getRoleOrThrowById(roleId);

        if (role.getPermissions() == null) {
            role.setPermissions(new ArrayList<>());
        }

        if (!role.getPermissions().contains(permission)) {
            role.getPermissions().add(permission);
        }

        return roleMapper.toDto(roleRepository.save(role));
    }

    // REMOVE PERMISSION (SAFE)
    @Override
    public RoleDto removePermission(Long roleId, Permission permission) {

        RoleEntity role = getRoleOrThrowById(roleId);

        if (role.getPermissions() != null) {
            role.getPermissions().remove(permission);
        }

        return roleMapper.toDto(roleRepository.save(role));
    }

    // LIST PERMISSIONS
    @Override
    public List<Permission> getPermissions(Long roleId) {

        RoleEntity role = getRoleOrThrowById(roleId);

        return role.getPermissions() == null
                ? new ArrayList<>()
                : new ArrayList<>(role.getPermissions());
    }

    // HELPER
    private RoleEntity getRoleOrThrowById(Long id) {
        return roleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ROLE, id));
    }
}
