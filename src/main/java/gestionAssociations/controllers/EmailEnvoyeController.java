package gestionAssociations.controllers;

import gestionAssociations.dto.EmailEnvoyeDto;
import gestionAssociations.services.EmailEnvoyeService;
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
@RequestMapping("/v1/emails-envoyes")
@Tag(name = "EmailEnvoye Controller", description = "Endpoints pour gérer les emails envoyés")
@RequiredArgsConstructor
public class EmailEnvoyeController {

    final EmailEnvoyeService emailEnvoyeService;

    // -----------------------------------------------------------------------
    // 🔵 Envoi back-office (authentifié)
    // -----------------------------------------------------------------------
    @Operation(summary = "Envoyer / créer un email depuis le back-office")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Email envoyé et enregistré"),
            @ApiResponse(responseCode = "400", description = "Requête invalide"),
            @ApiResponse(responseCode = "404", description = "Association non trouvée"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public EmailEnvoyeDto sendEmail(
            @Valid @RequestBody EmailEnvoyeDto dto) {
        return emailEnvoyeService.sendEmail(dto);
    }


    // Formulaire de contact public (non authentifié)

    @Operation(summary = "Envoyer un message depuis le formulaire de contact public")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Message envoyé et enregistré"),
            @ApiResponse(responseCode = "400", description = "Requête invalide"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @PostMapping(value = "/contact", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public EmailEnvoyeDto sendContactEmail(
            @Valid @RequestBody EmailEnvoyeDto dto) {
        return emailEnvoyeService.sendContactEmail(dto);
    }

    // Lecture

    @Operation(summary = "Récupérer un email par ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Email trouvé"),
            @ApiResponse(responseCode = "404", description = "Email non trouvé"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public EmailEnvoyeDto getEmailById(
            @Parameter(description = "ID de l'email", required = true)
            @PathVariable("id") Long id) {
        return emailEnvoyeService.getEmailById(id);
    }

    @Operation(summary = "Lister les emails avec filtres")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste récupérée"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @PageableAsQueryParam
    @ResponseStatus(HttpStatus.OK)
    public Page<EmailEnvoyeDto> getEmailsByFilters(
            @Parameter(description = "Filtrer par nom expéditeur")
            @RequestParam(value = "nomExpediteur", required = false) String nomExpediteur,
            @Parameter(description = "Filtrer par destinataire")
            @RequestParam(value = "destinataire", required = false) String destinataire,
            @Parameter(description = "Filtrer par sujet")
            @RequestParam(value = "sujet", required = false) String sujet,
            @Parameter(description = "Filtrer par statut (SUCCES ou ECHEC)")
            @RequestParam(value = "statutEnvoi", required = false) String statutEnvoi,
            @Parameter(description = "Filtrer par ID d'association")
            @RequestParam(value = "associationId", required = false) Long associationId,
            @Parameter(hidden = true) Pageable pageable) {
        return emailEnvoyeService.getEmailsByFilters(nomExpediteur, destinataire, sujet, statutEnvoi, associationId, pageable);
    }


    // 🗑Suppression

    @Operation(summary = "Supprimer un email par ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Email supprimé"),
            @ApiResponse(responseCode = "404", description = "Email non trouvé"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @DeleteMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public EmailEnvoyeDto deleteEmail(
            @Parameter(description = "ID de l'email", required = true)
            @PathVariable("id") Long id) {
        return emailEnvoyeService.deleteEmail(id);
    }
}