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

    final RoleService roleService;

    @Operation(summary = "Créer un rôle")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Rôle créé"),
            @ApiResponse(responseCode = "400", description = "Nom du rôle manquant"),
            @ApiResponse(responseCode = "409", description = "Rôle déjà existant"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public RoleDto createRole(
            @Valid @RequestBody RoleDto dto) {
        return roleService.createRole(dto);
    }

    @Operation(summary = "Mettre à jour un rôle")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Rôle mis à jour"),
            @ApiResponse(responseCode = "404", description = "Rôle non trouvé"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public RoleDto updateRole(
            @Parameter(description = "ID du rôle", required = true)
            @PathVariable("id") Long id,
            @Valid @RequestBody RoleDto dto) {
        dto.setId(id);
        return roleService.updateRole(dto);
    }

    @Operation(summary = "Récupérer un rôle par ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Rôle trouvé"),
            @ApiResponse(responseCode = "404", description = "Rôle non trouvé"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public RoleDto getRoleById(
            @Parameter(description = "ID du rôle", required = true)
            @PathVariable("id") Long id) {
        return roleService.getRoleById(id);
    }

    @Operation(summary = "Récupérer un rôle par nom")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Rôle trouvé"),
            @ApiResponse(responseCode = "404", description = "Rôle non trouvé"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @GetMapping(value = "/name/{name}", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public RoleDto getRoleByName(
            @Parameter(description = "Nom du rôle", required = true)
            @PathVariable("name") String name) {
        return roleService.getRoleByName(name);
    }

    @Operation(summary = "Lister les rôles avec filtre par nom")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste récupérée"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @PageableAsQueryParam
    @ResponseStatus(HttpStatus.OK)
    public Page<RoleDto> getRoles(
            @Parameter(description = "Filtrer par nom du rôle")
            @RequestParam(value = "name", required = false) String name,
            @Parameter(hidden = true) Pageable pageable) {
        return roleService.getRoles(name, pageable);
    }

    @Operation(summary = "Supprimer un rôle par ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Rôle supprimé"),
            @ApiResponse(responseCode = "404", description = "Rôle non trouvé"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @DeleteMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public RoleDto deleteRole(
            @Parameter(description = "ID du rôle", required = true)
            @PathVariable("id") Long id) {
        return roleService.deleteRole(id);
    }

    @Operation(summary = "Ajouter une permission à un rôle")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Permission ajoutée"),
            @ApiResponse(responseCode = "404", description = "Rôle non trouvé"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @PatchMapping(value = "/{roleName}/permissions/add", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public RoleDto addPermission(
            @Parameter(description = "Nom du rôle", required = true)
            @PathVariable("roleName") String roleName,
            @Parameter(description = "Permission à ajouter", required = true)
            @RequestParam("permission") Permission permission) {
        return roleService.addPermission(roleName, permission);
    }

    @Operation(summary = "Supprimer une permission d'un rôle")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Permission supprimée"),
            @ApiResponse(responseCode = "404", description = "Rôle non trouvé"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @PatchMapping(value = "/{roleName}/permissions/remove", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public RoleDto removePermission(
            @Parameter(description = "Nom du rôle", required = true)
            @PathVariable("roleName") String roleName,
            @Parameter(description = "Permission à supprimer", required = true)
            @RequestParam("permission") Permission permission) {
        return roleService.removePermission(roleName, permission);
    }

    @Operation(summary = "Lister les permissions d'un rôle")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste des permissions récupérée"),
            @ApiResponse(responseCode = "404", description = "Rôle non trouvé"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @GetMapping(value = "/{roleName}/permissions", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public List<Permission> getPermissions(
            @Parameter(description = "Nom du rôle", required = true)
            @PathVariable("roleName") String roleName) {
        return roleService.getPermissions(roleName);
    }
}
