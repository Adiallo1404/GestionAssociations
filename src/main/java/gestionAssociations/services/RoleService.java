package gestionAssociations.services;

import gestionAssociations.dto.RoleDto;
import gestionAssociations.enums.Permission;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;

public interface RoleService {

    // Création d'un rôle
    RoleDto createRole(RoleDto roleDto);

    // Mise à jour d'un rôle
    RoleDto updateRole(Long id, RoleDto roleDto);

    // Récupération par ID
    RoleDto getRoleById(Long id);

    // Récupération par nom
    RoleDto getRoleByName(String name);

    // Pagination + filtre par nom
    Page<RoleDto> getRoles(String name, Pageable pageable);

    // Suppression d'un rôle (CORRIGÉ)
    void deleteRole(Long id);

    // Ajout d'une permission à un rôle
    RoleDto addPermission(Long roleId, Permission permission);

    // Suppression d'une permission
    RoleDto removePermission(Long roleId, Permission permission);

    // Liste des permissions
    List<Permission> getPermissions(Long roleId);
}



