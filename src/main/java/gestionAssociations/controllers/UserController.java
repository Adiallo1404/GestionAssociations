package gestionAssociations.controllers;

import gestionAssociations.dto.UserDto;
import gestionAssociations.dto.filter.UserFilter;
import gestionAssociations.services.UserService;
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
@RequestMapping("/v1/users")
@Tag(name = "User Controller", description = "Endpoints pour gérer les utilisateurs")
@RequiredArgsConstructor
public class UserController {

    final UserService userService;

    @Operation(summary = "Créer un utilisateur")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Utilisateur créé"),
            @ApiResponse(responseCode = "400", description = "Requête invalide"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public UserDto createUser(@Valid @RequestBody UserDto dto) {
        return userService.createUser(dto);
    }

    @Operation(summary = "Mettre à jour un utilisateur")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Utilisateur mis à jour"),
            @ApiResponse(responseCode = "400", description = "Requête invalide"),
            @ApiResponse(responseCode = "404", description = "Utilisateur non trouvé"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public UserDto updateUser(
            @Parameter(description = "ID de l'utilisateur", required = true)
            @PathVariable("id") Long id,
            @Valid @RequestBody UserDto dto) {
        return userService.updateUser(id, dto);
    }

    @Operation(summary = "Récupérer un utilisateur par ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Utilisateur trouvé"),
            @ApiResponse(responseCode = "404", description = "Utilisateur non trouvé"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public UserDto getUserById(
            @Parameter(description = "ID de l'utilisateur", required = true)
            @PathVariable("id") Long id) {
        return userService.getUserById(id);
    }

    @Operation(summary = "Récupérer un utilisateur par email")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Utilisateur trouvé"),
            @ApiResponse(responseCode = "404", description = "Utilisateur non trouvé"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @GetMapping(value = "/email", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public UserDto getUserByEmail(
            @Parameter(description = "Email de l'utilisateur", required = true)
            @RequestParam("email") String email) {
        return userService.getUserByEmail(email);
    }

    @Operation(summary = "Supprimer un utilisateur")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Utilisateur supprimé"),
            @ApiResponse(responseCode = "404", description = "Utilisateur non trouvé"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @DeleteMapping(value = "/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUser(
            @Parameter(description = "ID de l'utilisateur", required = true)
            @PathVariable("id") Long id) {
        userService.deleteUser(id);
    }

    @Operation(summary = "Lister les utilisateurs avec filtres")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste récupérée"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @PageableAsQueryParam
    @ResponseStatus(HttpStatus.OK)
    public Page<UserDto> getUsersByFilters(
            @Parameter(description = "Email") @RequestParam(value = "email", required = false) String email,
            @Parameter(description = "Prénom") @RequestParam(value = "firstName", required = false) String firstName,
            @Parameter(description = "Nom") @RequestParam(value = "lastName", required = false) String lastName,
            @Parameter(description = "Actif") @RequestParam(value = "active", required = false) Boolean active,
            @Parameter(description = "Rôle global") @RequestParam(value = "globalRole", required = false) String globalRole,
            @Parameter(description = "ID de l'association") @RequestParam(value = "associationId", required = false) Long associationId,
            @Parameter(description = "Nom du rôle dans l'association") @RequestParam(value = "roleName", required = false) String roleName,
            @Parameter(hidden = true) Pageable pageable) {

        UserFilter filter = UserFilter.builder()
                .email(email)
                .firstName(firstName)
                .lastName(lastName)
                .active(active)
                .globalRole(globalRole)
                .associationId(associationId)
                .roleName(roleName)
                .build();

        return userService.getUsersByFilters(filter, pageable);
    }
}
