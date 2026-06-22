package gestionAssociations.controllers;

import gestionAssociations.dto.ChangePasswordRequestDto;
import gestionAssociations.dto.CreateUserDto;
import gestionAssociations.dto.UserDto;
import gestionAssociations.dto.filter.UserFilter;
import gestionAssociations.security.KeycloakAdminService;
import gestionAssociations.services.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springdoc.core.converters.models.PageableAsQueryParam;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/v1/users")
@Tag(name = "User", description = "Endpoints for managing users")
@RequiredArgsConstructor
public class UserController {

    private final UserService          userService;
    private final KeycloakAdminService keycloakAdminService;

    // Self-service profile endpoints

    @Operation(summary = "Get my profile")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Profile retrieved"),
            @ApiResponse(responseCode = "401", description = "Unauthenticated"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping(value = "/me", produces = MediaType.APPLICATION_JSON_VALUE)
    public UserDto getMyProfile() {
        return userService.getMyProfile();
    }

    @Operation(summary = "Update my profile")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Profile updated"),
            @ApiResponse(responseCode = "400", description = "Invalid request body"),
            @ApiResponse(responseCode = "401", description = "Unauthenticated"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PutMapping(value = "/me",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public UserDto updateMyProfile(@Valid @RequestBody UserDto dto) {
        return userService.updateMyProfile(dto);
    }

    // Admin user management endpoints

    @Operation(summary = "Create a user (admin only) — creates the Keycloak account then the local record")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "User created"),
            @ApiResponse(responseCode = "400", description = "Invalid request body"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public UserDto createUser(@Valid @RequestBody CreateUserDto dto) {

        String role = dto.getGlobalRole() != null
                ? dto.getGlobalRole().name()
                : "USER";

        String keycloakId = keycloakAdminService.createUser(
                dto.getEmail(),
                dto.getFirstName(),
                dto.getLastName(),
                dto.getPassword(),
                role
        );

        dto.setKeycloakId(keycloakId);
        try {
            return userService.createUser(dto);
        } catch (Exception e) {
            log.error("DB creation failed after Keycloak creation, rolling back Keycloak account {}", keycloakId, e);
            keycloakAdminService.deleteUser(keycloakId);
            throw e;
        }
    }

    @Operation(summary = "Update a user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User updated"),
            @ApiResponse(responseCode = "400", description = "Invalid request body"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "User not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PutMapping(value = "/{id}",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public UserDto updateUser(
            @Parameter(description = "User ID", required = true)
            @PathVariable("id") Long id,
            @Valid @RequestBody UserDto dto) {
        return userService.updateUser(id, dto);
    }

    @Operation(summary = "Change a user's password (self or super admin only)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Password changed"),
            @ApiResponse(responseCode = "400", description = "Invalid password"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    @PutMapping(value = "/{id}/password", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changePassword(
            @Parameter(description = "User ID", required = true)
            @PathVariable("id") Long id,
            @Valid @RequestBody ChangePasswordRequestDto dto) {
        userService.changePassword(id, dto.getNewPassword());
    }

    @Operation(summary = "Get a user by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User found"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "User not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public UserDto getUserById(
            @Parameter(description = "User ID", required = true)
            @PathVariable("id") Long id) {
        return userService.getUserById(id);
    }

    @Operation(summary = "Get a user by email")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User found"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "User not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping(value = "/email", produces = MediaType.APPLICATION_JSON_VALUE)
    public UserDto getUserByEmail(
            @Parameter(description = "User email address", required = true)
            @RequestParam("email") String email) {
        return userService.getUserByEmail(email);
    }

    @Operation(summary = "Delete a user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "User deleted"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "User not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @DeleteMapping(value = "/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUser(
            @Parameter(description = "User ID", required = true)
            @PathVariable("id") Long id) {
        userService.deleteUser(id);
    }

    @Operation(summary = "List users with filters")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "List retrieved"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @PageableAsQueryParam
    public Page<UserDto> getUsersByFilters(
            @Parameter(description = "Filter by email")
            @RequestParam(value = "email", required = false) String email,
            @Parameter(description = "Filter by first name")
            @RequestParam(value = "firstName", required = false) String firstName,
            @Parameter(description = "Filter by last name")
            @RequestParam(value = "lastName", required = false) String lastName,
            @Parameter(description = "Filter by active status")
            @RequestParam(value = "active", required = false) Boolean active,
            @Parameter(description = "Filter by association ID")
            @RequestParam(value = "associationId", required = false) Long associationId,
            @Parameter(hidden = true) Pageable pageable) {

        UserFilter filter = UserFilter.builder()
                .email(email)
                .firstName(firstName)
                .lastName(lastName)
                .active(active)
                .associationId(associationId)
                .build();

        return userService.searchUsers(filter, pageable);
    }
}