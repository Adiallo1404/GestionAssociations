package gestionAssociations.services;

import gestionAssociations.dto.MemberDto;
import gestionAssociations.dto.RoleDto;
import gestionAssociations.dto.filter.MemberFilter;
import gestionAssociations.entity.MemberEntity;
import gestionAssociations.enums.Permission;
import gestionAssociations.exception.ResourceAlreadyExistException;
import gestionAssociations.exception.ResourceNotFoundException;
import gestionAssociations.mapper.MemberMapper;
import gestionAssociations.repository.MemberRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

import java.text.MessageFormat;
import java.util.List;

public interface RoleService {

    // Création d'un rôle
    RoleDto createRole(RoleDto roleDto);

    // Mise à jour d'un rôle
    RoleDto updateRole(RoleDto roleDto);

    // Récupération par ID
    RoleDto getRoleById(Long id);

    // Récupération par nom
    RoleDto getRoleByName(String name);

    // Pagination + filtre par nom
    Page<RoleDto> getRoles(String name, Pageable pageable);

    // Suppression d'un rôle par ID
    RoleDto deleteRole(Long id);

    // Ajout d'une permission (Enum) à un rôle
    RoleDto addPermission(String roleName, Permission permission);

    // Suppression d'une permission (Enum) d'un rôle
    RoleDto removePermission(String roleName, Permission permission);

    // Liste des permissions (Enum) d'un rôle
    List<Permission> getPermissions(String roleName);
}




