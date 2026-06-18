package gestionAssociations.services;

import gestionAssociations.dto.RoleDto;
import gestionAssociations.enums.Permission;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface RoleService {

    /**
     * Creates a new role.
     * Throws an exception if a role with the same name already exists.
     *
     * @param dto the role data to create
     * @return the created role
     */
    RoleDto createRole(RoleDto dto);

    /**
     * Updates an existing role by its ID.
     * Throws an exception if the role is not found.
     *
     * @param id  the ID of the role to update
     * @param dto the updated role data
     * @return the updated role
     */
    RoleDto updateRole(Long id, RoleDto dto);

    /**
     * Retrieves a role by its ID.
     * Throws an exception if the role is not found.
     *
     * @param id the ID of the role
     * @return the role found
     */
    RoleDto getRoleById(Long id);

    /**
     * Retrieves a role by its name.
     * Throws an exception if the role is not found.
     *
     * @param name the name of the role
     * @return the role found
     */
    RoleDto getRoleByName(String name);

    /**
     * Returns a paginated list of roles, optionally filtered by name.
     *
     * @param name     the name filter (optional)
     * @param pageable pagination and sorting information
     * @return a page of matching roles
     */
    Page<RoleDto> getRoles(String name, Pageable pageable);

    /**
     * Deletes a role by its ID.
     * Throws an exception if the role is not found.
     *
     * @param id the ID of the role to delete
     */
    void deleteRole(Long id);

    /**
     * Adds a permission to an existing role.
     * Throws an exception if the role is not found.
     *
     * @param roleId     the ID of the role
     * @param permission the permission to add
     * @return the updated role
     */
    RoleDto addPermission(Long roleId, Permission permission);

    /**
     * Removes a permission from an existing role.
     * Throws an exception if the role is not found.
     *
     * @param roleId     the ID of the role
     * @param permission the permission to remove
     * @return the updated role
     */
    RoleDto removePermission(Long roleId, Permission permission);

    /**
     * Returns all permissions assigned to a given role.
     * Throws an exception if the role is not found.
     *
     * @param roleId the ID of the role
     * @return list of permissions
     */
    List<Permission> getPermissions(Long roleId);
}