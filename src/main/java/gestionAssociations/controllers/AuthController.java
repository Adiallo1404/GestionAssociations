package gestionAssociations.controllers;

import gestionAssociations.dto.CreateUserDto;
import gestionAssociations.dto.LoginRequestDto;
import gestionAssociations.dto.LoginResponseDto;
import gestionAssociations.dto.RefreshTokenRequestDto;
import gestionAssociations.security.CustomUserDetails;
import gestionAssociations.security.JwtService;
import gestionAssociations.services.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Auth Controller", description = "Authentification")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserService userService;
    private final UserDetailsService userDetailsService;
    private final PasswordEncoder passwordEncoder;

    @Operation(summary = "Inscription - crée un compte et retourne un token JWT")
    @PostMapping(value = "/register", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public LoginResponseDto register(@Valid @RequestBody CreateUserDto dto) {
        userService.createUser(dto);

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(dto.getEmail(), dto.getPassword())
        );

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        String token = jwtService.generateToken(userDetails);

        return new LoginResponseDto(token);
    }

    @Operation(summary = "Login - retourne un token JWT")
    @PostMapping(value = "/login", consumes = MediaType.APPLICATION_JSON_VALUE)
    public LoginResponseDto login(@Valid @RequestBody LoginRequestDto dto) {

        // 🔍 DEBUG TEMPORAIRE
        String storedHash = "$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.";
        System.out.println("🔑 PASSWORD REÇU: [" + dto.getPassword() + "]");
        System.out.println("🔑 MATCH: " + passwordEncoder.matches(dto.getPassword(), storedHash));

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(dto.getEmail(), dto.getPassword())
        );

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        String token = jwtService.generateToken(userDetails);

        return new LoginResponseDto(token);
    }

    @Operation(summary = "Refresh token - renouvelle le JWT sans se reconnecter")
    @PostMapping(value = "/refresh-token", consumes = MediaType.APPLICATION_JSON_VALUE)
    public LoginResponseDto refreshToken(@Valid @RequestBody RefreshTokenRequestDto dto) {

        String token = dto.getToken();
        String userEmail = jwtService.extractUsername(token);

        if (userEmail == null) {
            throw new RuntimeException("Token invalide");
        }

        if (jwtService.isTokenExpired(token)) {
            throw new RuntimeException("Token expiré, veuillez vous reconnecter");
        }

        UserDetails userDetails = userDetailsService.loadUserByUsername(userEmail);
        String newToken = jwtService.generateToken(userDetails);

        return new LoginResponseDto(newToken);
    }
}