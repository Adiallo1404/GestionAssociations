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
    RoleMapper     roleMapper;

    @Override
    public RoleDto createRole(RoleDto dto) {

        if (roleRepository.existsByName(dto.getName())) {
            throw new ResourceAlreadyExistException(ROLE, dto.getName());
        }

        RoleEntity saved = roleRepository.save(roleMapper.toEntity(dto));
        log.info("createRole ok - id: {}", saved.getId());
        return roleMapper.toDto(saved);
    }

    @Override
    public RoleDto updateRole(Long id, RoleDto dto) {

        RoleEntity existing = getRoleOrThrow(id);

        // Delegate field mapping to the mapper to avoid manual setter chains
        roleMapper.updateEntity(dto, existing);

        // Merge permissions separately — requires explicit clear + addAll
        if (dto.getPermissions() != null) {
            existing.getPermissions().clear();
            existing.getPermissions().addAll(dto.getPermissions());
        }

        RoleEntity updated = roleRepository.save(existing);
        log.info("updateRole ok - id: {}", updated.getId());
        return roleMapper.toDto(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public RoleDto getRoleById(Long id) {
        return roleMapper.toDto(getRoleOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public RoleDto getRoleByName(String name) {
        RoleEntity entity = roleRepository.findByName(name)
                .orElseThrow(() -> new ResourceNotFoundException(ROLE, name));
        return roleMapper.toDto(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<RoleDto> getRoles(String name, Pageable pageable) {
        return roleRepository.findAllByFilters(name, pageable)
                .map(roleMapper::toDto);
    }

    @Override
    public void deleteRole(Long id) {
        roleRepository.delete(getRoleOrThrow(id));
        log.info("deleteRole ok - id: {}", id);
    }

    @Override
    public RoleDto addPermission(Long roleId, Permission permission) {
        RoleEntity role = getRoleOrThrow(roleId);
        // Set prevents duplicates — add() is a no-op if permission already exists
        role.getPermissions().add(permission);
        log.info("addPermission ok - roleId: {}, permission: {}", roleId, permission);
        return roleMapper.toDto(roleRepository.save(role));
    }

    @Override
    public RoleDto removePermission(Long roleId, Permission permission) {
        RoleEntity role = getRoleOrThrow(roleId);
        role.getPermissions().remove(permission);
        log.info("removePermission ok - roleId: {}, permission: {}", roleId, permission);
        return roleMapper.toDto(roleRepository.save(role));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Permission> getPermissions(Long roleId) {
        return new ArrayList<>(getRoleOrThrow(roleId).getPermissions());
    }

    private RoleEntity getRoleOrThrow(Long id) {
        return roleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ROLE, id));
    }
}