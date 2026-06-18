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
@Tag(name = "Role", description = "Endpoints for managing roles and their permissions")
@RequiredArgsConstructor
public class RoleController {

    private final RoleService roleService;

    @Operation(summary = "Create a role")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Role created"),
            @ApiResponse(responseCode = "400", description = "Invalid request body"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "409", description = "Role already exists"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public RoleDto createRole(@Valid @RequestBody RoleDto dto) {
        return roleService.createRole(dto);
    }

    @Operation(summary = "Update a role")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Role updated"),
            @ApiResponse(responseCode = "400", description = "Invalid request body"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Role not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public RoleDto updateRole(
            @Parameter(description = "Role ID", required = true)
            @PathVariable Long id,
            @Valid @RequestBody RoleDto dto) {
        return roleService.updateRole(id, dto);
    }

    @Operation(summary = "Get a role by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Role found"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Role not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public RoleDto getRoleById(
            @Parameter(description = "Role ID", required = true)
            @PathVariable Long id) {
        return roleService.getRoleById(id);
    }

    @Operation(summary = "Get a role by name")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Role found"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Role not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping(value = "/name/{name}", produces = MediaType.APPLICATION_JSON_VALUE)
    public RoleDto getRoleByName(
            @Parameter(description = "Role name", required = true)
            @PathVariable String name) {
        return roleService.getRoleByName(name);
    }

    @Operation(summary = "List roles with optional name filter")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "List retrieved"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @PageableAsQueryParam
    public Page<RoleDto> getRoles(
            @Parameter(description = "Filter by name") @RequestParam(required = false) String name,
            @Parameter(hidden = true) Pageable pageable) {
        return roleService.getRoles(name, pageable);
    }

    @Operation(summary = "Delete a role")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Role deleted"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Role not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteRole(
            @Parameter(description = "Role ID", required = true)
            @PathVariable Long id) {
        roleService.deleteRole(id);
    }

    @Operation(summary = "Add a permission to a role")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Permission added"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Role not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PatchMapping("/{roleId}/permissions/add")
    public RoleDto addPermission(
            @Parameter(description = "Role ID", required = true)
            @PathVariable Long roleId,
            @Parameter(description = "Permission to add", required = true)
            @RequestParam Permission permission) {
        return roleService.addPermission(roleId, permission);
    }

    @Operation(summary = "Remove a permission from a role")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Permission removed"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Role not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PatchMapping("/{roleId}/permissions/remove")
    public RoleDto removePermission(
            @Parameter(description = "Role ID", required = true)
            @PathVariable Long roleId,
            @Parameter(description = "Permission to remove", required = true)
            @RequestParam Permission permission) {
        return roleService.removePermission(roleId, permission);
    }

    @Operation(summary = "List permissions of a role")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Permissions retrieved"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Role not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping(value = "/{roleId}/permissions", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<Permission> getPermissions(
            @Parameter(description = "Role ID", required = true)
            @PathVariable Long roleId) {
        return roleService.getPermissions(roleId);
    }
}