package gestionAssociations.controllers;

import gestionAssociations.dto.EmailCodeDto;
import gestionAssociations.services.EmailCodeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/email-codes")
@Tag(name = "EmailCode Controller", description = "Endpoints pour gérer les codes de vérification email")
@RequiredArgsConstructor
public class EmailCodeController {

    final EmailCodeService emailCodeService;

    @Operation(summary = "Générer un code de vérification pour un email")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Code généré et envoyé"),
            @ApiResponse(responseCode = "400", description = "Email invalide"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @PostMapping(value = "/generate", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public EmailCodeDto generateCode(
            @Parameter(description = "Adresse email du destinataire", required = true)
            @RequestParam("email") String email) {
        return emailCodeService.generateCode(email);
    }

    @Operation(summary = "Vérifier un code pour un email donné")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Code vérifié avec succès"),
            @ApiResponse(responseCode = "404", description = "Code expiré ou invalide"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @GetMapping(value = "/verify", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public EmailCodeDto verifyCode(
            @Parameter(description = "Adresse email associée au code", required = true)
            @RequestParam("email") String email,
            @Parameter(description = "Code de vérification reçu", required = true)
            @RequestParam("code") String code) {
        return emailCodeService.verifyCode(email, code);
    }

    @Operation(summary = "Supprimer les codes expirés")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Codes expirés supprimés"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @DeleteMapping(value = "/expired", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public EmailCodeDto deleteExpiredCodes() {
        return emailCodeService.deleteExpiredCodes();
    }
}
