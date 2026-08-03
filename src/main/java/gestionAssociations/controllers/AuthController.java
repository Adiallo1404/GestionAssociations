package gestionAssociations.controllers;

import gestionAssociations.dto.CreateUserDto;
import gestionAssociations.security.KeycloakAdminService;
import gestionAssociations.services.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/auth")
@Tag(name = "Auth Controller", description = "Authentication")
@RequiredArgsConstructor
public class AuthController {

    private final UserService          userService;
    private final KeycloakAdminService keycloakAdminService;

    @Operation(summary = "Register - creates the account (Keycloak then DB). Login is handled by Keycloak.")
    @PostMapping(value = "/register", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> register(@Valid @RequestBody CreateUserDto dto) {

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
            userService.createUser(dto);
        } catch (Exception e) {
            log.error("DB creation failed after Keycloak creation, rolling back Keycloak account {}", keycloakId, e);
            keycloakAdminService.deleteUser(keycloakId);
            throw e;
        }

        return Map.of(
                "message", "Account created successfully",
                "email", dto.getEmail()
        );
    }
}