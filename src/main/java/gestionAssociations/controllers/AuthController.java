package gestionAssociations.controllers;

import gestionAssociations.dto.*;
import gestionAssociations.security.CustomUserDetails;
import gestionAssociations.security.JwtService;
import gestionAssociations.services.impl.PasswordResetServiceImpl;
import gestionAssociations.services.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/auth")
@Tag(name = "Auth Controller", description = "Authentification")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager   authenticationManager;
    private final JwtService              jwtService;
    private final UserService             userService;
    private final UserDetailsService      userDetailsService;
    private final PasswordResetServiceImpl  passwordResetService; // ✅ nouveau

    @Operation(summary = "Inscription - crée un compte et retourne un token JWT")
    @PostMapping(value = "/register", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public LoginResponseDto register(@Valid @RequestBody CreateUserDto dto) {

        userService.createUser(dto);

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(dto.getEmail(), dto.getPassword())
        );

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        String globalRole = userDetails.getUser().getGlobalRole().name();
        String token = jwtService.generateToken(userDetails, globalRole);

        return new LoginResponseDto(token);
    }

    @Operation(summary = "Login - retourne un token JWT")
    @PostMapping(value = "/login", consumes = MediaType.APPLICATION_JSON_VALUE)
    public LoginResponseDto login(@Valid @RequestBody LoginRequestDto dto) {

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(dto.getEmail(), dto.getPassword())
        );

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        String globalRole = userDetails.getUser().getGlobalRole().name();
        String token = jwtService.generateToken(userDetails, globalRole);

        return new LoginResponseDto(token);
    }

    @Operation(summary = "Refresh token - renouvelle le JWT sans se reconnecter")
    @PostMapping(value = "/refresh-token", consumes = MediaType.APPLICATION_JSON_VALUE)
    public LoginResponseDto refreshToken(@Valid @RequestBody RefreshTokenRequestDto dto) {

        String token     = dto.getToken();
        String userEmail = jwtService.extractUsername(token);

        if (userEmail == null)
            throw new RuntimeException("Token invalide");

        if (jwtService.isTokenExpired(token))
            throw new RuntimeException("Token expiré, veuillez vous reconnecter");

        UserDetails userDetails = userDetailsService.loadUserByUsername(userEmail);
        CustomUserDetails customUserDetails = (CustomUserDetails) userDetails;
        String globalRole = customUserDetails.getUser().getGlobalRole().name();
        String newToken = jwtService.generateToken(userDetails, globalRole);

        return new LoginResponseDto(newToken);
    }

    // ✅ NOUVEAU — Mot de passe oublié
    @Operation(summary = "Mot de passe oublié — envoie un email de réinitialisation")
    @PostMapping(value = "/forgot-password", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, String>> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequestDto dto) {
        try {
            passwordResetService.sendResetEmail(dto.getEmail());
        } catch (Exception e) {
            // ⚠️ On log mais on ne révèle pas l'erreur au client
            log.warn("forgot-password: {}", e.getMessage());
        }
        // Toujours retourner OK — ne révèle pas si l'email existe en base
        return ResponseEntity.ok(Map.of(
                "message", "Si ce compte existe, un email a été envoyé."
        ));
    }

    // ✅ NOUVEAU — Réinitialiser le mot de passe
    @Operation(summary = "Réinitialiser le mot de passe avec un token")
    @PostMapping(value = "/reset-password", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, String>> resetPassword(
            @Valid @RequestBody ResetPasswordRequestDto dto) {
        try {
            passwordResetService.resetPassword(dto.getToken(), dto.getNewPassword());
            return ResponseEntity.ok(Map.of(
                    "message", "Mot de passe réinitialisé avec succès"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }
}