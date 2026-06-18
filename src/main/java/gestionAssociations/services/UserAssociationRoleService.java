package gestionAssociations.services;

import gestionAssociations.dto.UserAssociationRoleDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UserAssociationRoleService {

    /**
     * Assigns a role to a user in an association.
     * Throws an exception if the user is already assigned to the association.
     *
     * @param dto the role assignment data
     * @return the created role assignment
     */
    UserAssociationRoleDto assignRole(UserAssociationRoleDto dto);

    /**
     * Updates the role of a user in an association.
     * Throws an exception if the assignment is not found.
     *
     * @param id  the ID of the role assignment to update
     * @param dto the updated role assignment data
     * @return the updated role assignment
     */
    UserAssociationRoleDto updateRole(Long id, UserAssociationRoleDto dto);

    /**
     * Returns the role assignment for a given user and association.
     * Throws an exception if no assignment exists.
     *
     * @param userId        the ID of the user
     * @param associationId the ID of the association
     * @return the role assignment found
     */
    UserAssociationRoleDto getRoleByUserAndAssociation(Long userId, Long associationId);

    /**
     * Returns a paginated list of role assignments matching the given criteria.
     * All filter parameters are optional.
     *
     * @param userId        filter by user ID (optional)
     * @param associationId filter by association ID (optional)
     * @param roleId        filter by role ID (optional)
     * @param pageable      pagination and sorting information
     * @return a page of matching role assignments
     */
    Page<UserAssociationRoleDto> getRolesByFilters(Long userId, Long associationId, Long roleId, Pageable pageable);

    /**
     * Removes a user from an association by deleting their role assignment.
     * Throws an exception if the assignment is not found.
     *
     * @param id the ID of the role assignment to remove
     */
    void removeRole(Long id);
}