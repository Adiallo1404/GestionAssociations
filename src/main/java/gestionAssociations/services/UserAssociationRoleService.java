package gestionAssociations.services;

import gestionAssociations.dto.UserAssociationRoleDto;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UserAssociationRoleService {

    UserAssociationRoleDto assignRole(@Valid UserAssociationRoleDto userAssociationRoleDto);

    /* Changer le rôle d'un utilisateur dans une association */
    UserAssociationRoleDto updateRole(Long id, @Valid UserAssociationRoleDto userAssociationRoleDto);

    /* Récupérer l'affectation d'un utilisateur dans une association */
    UserAssociationRoleDto getRoleByUserAndAssociation(Long userId, Long associationId);

    /* Récupérer toutes les affectations paginées avec filtres */
    Page<UserAssociationRoleDto> getRolesByFilters(Long userId, Long associationId, Long roleId, Pageable pageable);

    /* Retirer un utilisateur d'une association */
    UserAssociationRoleDto removeRole(Long id);
}
