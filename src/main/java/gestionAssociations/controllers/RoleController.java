package gestionAssociations.controllers;

import gestionAssociations.dto.RoleDto;
import gestionAssociations.enums.Permission;
import gestionAssociations.services.RoleService;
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

import java.util.List;

@RestController
@RequestMapping("/v1/roles")
@Tag(name = "Role Controller", description = "Endpoints pour gérer les rôles et leurs permissions")
@RequiredArgsConstructor
public class RoleController {

    private final RoleService roleService;

    // CREATE
    @Operation(summary = "Créer un rôle")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Rôle créé"),
            @ApiResponse(responseCode = "400", description = "Données invalides"),
            @ApiResponse(responseCode = "409", description = "Rôle déjà existant"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public RoleDto createRole(@Valid @RequestBody RoleDto dto) {
        return roleService.createRole(dto);
    }

    // UPDATE
    @Operation(summary = "Modifier un rôle")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Rôle modifié"),
            @ApiResponse(responseCode = "404", description = "Rôle introuvable")
    })
    @PutMapping(value = "/{id}",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public RoleDto updateRole(
            @Parameter(description = "ID du rôle")
            @PathVariable Long id,
            @Valid @RequestBody RoleDto dto) {

        return roleService.updateRole(id, dto);
    }

    // GET BY ID
    @Operation(summary = "Récupérer un rôle par ID")
    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public RoleDto getRoleById(@PathVariable Long id) {
        return roleService.getRoleById(id);
    }

    // GET BY NAME
    @Operation(summary = "Récupérer un rôle par nom")
    @GetMapping(value = "/name/{name}", produces = MediaType.APPLICATION_JSON_VALUE)
    public RoleDto getRoleByName(@PathVariable String name) {
        return roleService.getRoleByName(name);
    }

    // LIST
    @Operation(summary = "Lister les rôles")
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @PageableAsQueryParam
    public Page<RoleDto> getRoles(
            @RequestParam(value = "name", required = false) String name,
            Pageable pageable) {

        return roleService.getRoles(name, pageable);
    }

    // DELETE
    @Operation(summary = "Supprimer un rôle")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Rôle supprimé"),
            @ApiResponse(responseCode = "404", description = "Rôle introuvable")
    })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteRole(@PathVariable Long id) {
        roleService.deleteRole(id);
    }

    // ADD PERMISSION
    @Operation(summary = "Ajouter une permission à un rôle")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Permission ajoutée"),
            @ApiResponse(responseCode = "404", description = "Rôle introuvable")
    })
    @PatchMapping("/{roleId}/permissions/add")
    public RoleDto addPermission(
            @Parameter(description = "ID du rôle")
            @PathVariable Long roleId,
            @RequestParam Permission permission) {

        return roleService.addPermission(roleId, permission);
    }

    // REMOVE PERMISSION
    @Operation(summary = "Supprimer une permission d'un rôle")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Permission supprimée"),
            @ApiResponse(responseCode = "404", description = "Rôle introuvable")
    })
    @PatchMapping("/{roleId}/permissions/remove")
    public RoleDto removePermission(
            @PathVariable Long roleId,
            @RequestParam Permission permission) {

        return roleService.removePermission(roleId, permission);
    }

    // GET PERMISSIONS
    @Operation(summary = "Lister les permissions d'un rôle")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Permissions récupérées"),
            @ApiResponse(responseCode = "404", description = "Rôle introuvable")
    })
    @GetMapping("/{roleId}/permissions")
    public List<Permission> getPermissions(@PathVariable Long roleId) {
        return roleService.getPermissions(roleId);
    }
}
