package gestionAssociations.controllers;

import gestionAssociations.dto.UserAssociationRoleDto;
import gestionAssociations.services.UserAssociationRoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.converters.models.PageableAsQueryParam;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/user-association-roles")
@Tag(name = "UserAssociationRole Controller", description = "Endpoints pour gérer les affectations de rôles dans les associations")
@RequiredArgsConstructor
public class UserAssociationRoleController {

    final UserAssociationRoleService userAssociationRoleService;

    @Operation(summary = "Affecter un rôle à un utilisateur dans une association")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Rôle affecté"),
            @ApiResponse(responseCode = "400", description = "Requête invalide"),
            @ApiResponse(responseCode = "409", description = "Affectation déjà existante"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public UserAssociationRoleDto assignRole(@Valid @RequestBody UserAssociationRoleDto dto) {
        return userAssociationRoleService.assignRole(dto);
    }

    @Operation(summary = "Modifier le rôle d'un utilisateur dans une association")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Rôle mis à jour"),
            @ApiResponse(responseCode = "400", description = "Requête invalide"),
            @ApiResponse(responseCode = "404", description = "Affectation non trouvée"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public UserAssociationRoleDto updateRole(
            @Parameter(description = "ID de l'affectation", required = true)
            @PathVariable("id") Long id,
            @Valid @RequestBody UserAssociationRoleDto dto) {
        return userAssociationRoleService.updateRole(id, dto);
    }

    @Operation(summary = "Récupérer l'affectation d'un utilisateur dans une association")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Affectation trouvée"),
            @ApiResponse(responseCode = "404", description = "Affectation non trouvée"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public UserAssociationRoleDto getRoleByUserAndAssociation(
            @Parameter(description = "ID de l'utilisateur", required = true)
            @RequestParam("userId") Long userId,
            @Parameter(description = "ID de l'association", required = true)
            @RequestParam("associationId") Long associationId) {
        return userAssociationRoleService.getRoleByUserAndAssociation(userId, associationId);
    }

    @Operation(summary = "Lister les affectations avec filtres")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste récupérée"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @GetMapping(value = "/search", produces = MediaType.APPLICATION_JSON_VALUE)
    @PageableAsQueryParam
    @ResponseStatus(HttpStatus.OK)
    public Page<UserAssociationRoleDto> getRolesByFilters(
            @Parameter(description = "ID de l'utilisateur")
            @RequestParam(value = "userId", required = false) Long userId,
            @Parameter(description = "ID de l'association")
            @RequestParam(value = "associationId", required = false) Long associationId,
            @Parameter(description = "ID du rôle")
            @RequestParam(value = "roleId", required = false) Long roleId,
            @Parameter(hidden = true) Pageable pageable) {
        return userAssociationRoleService.getRolesByFilters(userId, associationId, roleId, pageable);
    }

    @Operation(summary = "Retirer un utilisateur d'une association")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Affectation supprimée, DTO retourné"),
            @ApiResponse(responseCode = "404", description = "Affectation non trouvée"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @DeleteMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public UserAssociationRoleDto removeRole(
            @Parameter(description = "ID de l'affectation", required = true)
            @PathVariable("id") Long id) {
        return userAssociationRoleService.removeRole(id);
    }
}
