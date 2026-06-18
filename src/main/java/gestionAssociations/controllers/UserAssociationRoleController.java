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
@Tag(name = "UserAssociationRole", description = "Endpoints for managing user role assignments in associations")
@RequiredArgsConstructor
public class UserAssociationRoleController {

    private final UserAssociationRoleService userAssociationRoleService;

    @Operation(summary = "Assign a role to a user in an association")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Role assigned"),
            @ApiResponse(responseCode = "400", description = "Invalid request body"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "409", description = "Role assignment already exists"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public UserAssociationRoleDto assignRole(@Valid @RequestBody UserAssociationRoleDto dto) {
        return userAssociationRoleService.assignRole(dto);
    }

    @Operation(summary = "Update a user's role in an association")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Role updated"),
            @ApiResponse(responseCode = "400", description = "Invalid request body"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Role assignment not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public UserAssociationRoleDto updateRole(
            @Parameter(description = "Role assignment ID", required = true)
            @PathVariable("id") Long id,
            @Valid @RequestBody UserAssociationRoleDto dto) {
        return userAssociationRoleService.updateRole(id, dto);
    }

    @Operation(summary = "Get the role assignment for a user in an association")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Role assignment found"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Role assignment not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public UserAssociationRoleDto getRoleByUserAndAssociation(
            @Parameter(description = "User ID", required = true)
            @RequestParam("userId") Long userId,
            @Parameter(description = "Association ID", required = true)
            @RequestParam("associationId") Long associationId) {
        return userAssociationRoleService.getRoleByUserAndAssociation(userId, associationId);
    }

    @Operation(summary = "List role assignments with filters")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "List retrieved"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping(value = "/search", produces = MediaType.APPLICATION_JSON_VALUE)
    @PageableAsQueryParam
    public Page<UserAssociationRoleDto> getRolesByFilters(
            @Parameter(description = "User ID") @RequestParam(required = false) Long userId,
            @Parameter(description = "Association ID") @RequestParam(required = false) Long associationId,
            @Parameter(description = "Role ID") @RequestParam(required = false) Long roleId,
            @Parameter(hidden = true) Pageable pageable) {
        return userAssociationRoleService.getRolesByFilters(userId, associationId, roleId, pageable);
    }

    @Operation(summary = "Remove a user from an association")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Role assignment deleted"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Role assignment not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @DeleteMapping(value = "/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeRole(
            @Parameter(description = "Role assignment ID", required = true)
            @PathVariable("id") Long id) {
        userAssociationRoleService.removeRole(id);
    }
}