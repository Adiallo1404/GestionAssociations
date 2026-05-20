package gestionAssociations.controllers;

import gestionAssociations.dto.BureauDto;
import gestionAssociations.services.BureauService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v1/bureaux")
@Tag(name = "Bureau Controller", description = "Endpoints pour gérer les bureaux")
@RequiredArgsConstructor
public class BureauController {

    final BureauService bureauService;

    // CRUD
    @Operation(summary = "Créer un bureau")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Bureau créé"),
            @ApiResponse(responseCode = "400", description = "Requête invalide"),
            @ApiResponse(responseCode = "409", description = "Membre a déjà un poste actif"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public BureauDto createBureau(@Valid @RequestBody BureauDto dto) {
        return bureauService.createBureau(dto);
    }

    @Operation(summary = "Mettre à jour un bureau")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Bureau mis à jour"),
            @ApiResponse(responseCode = "404", description = "Bureau non trouvé"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public BureauDto updateBureau(
            @Parameter(description = "ID du bureau", required = true)
            @PathVariable("id") Long id,
            @Valid @RequestBody BureauDto dto) {
        return bureauService.updateBureau(id, dto);
    }

    @Operation(summary = "Récupérer un bureau par ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Bureau trouvé"),
            @ApiResponse(responseCode = "404", description = "Bureau non trouvé"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public BureauDto getBureauById(
            @Parameter(description = "ID du bureau", required = true)
            @PathVariable("id") Long id) {
        return bureauService.getBureauById(id);
    }

    @Operation(summary = "Supprimer un bureau")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Bureau supprimé"),
            @ApiResponse(responseCode = "404", description = "Bureau non trouvé"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @DeleteMapping(value = "/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteBureau(
            @Parameter(description = "ID du bureau", required = true)
            @PathVariable("id") Long id) {
        bureauService.deleteBureau(id);
    }


    // Lecture par association


    @Operation(summary = "Récupérer tous les bureaux d'une association")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste récupérée"),
            @ApiResponse(responseCode = "404", description = "Association non trouvée"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @GetMapping(value = "/association/{associationId}", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public List<BureauDto> getBureauByAssociation(
            @Parameter(description = "ID de l'association", required = true)
            @PathVariable("associationId") Long associationId) {
        return bureauService.getBureauByAssociation(associationId);
    }

    @Operation(summary = "Récupérer les bureaux actifs d'une association")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste récupérée"),
            @ApiResponse(responseCode = "404", description = "Association non trouvée"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @GetMapping(value = "/association/{associationId}/actif", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public List<BureauDto> getBureauActifByAssociation(
            @Parameter(description = "ID de l'association", required = true)
            @PathVariable("associationId") Long associationId) {
        return bureauService.getBureauActifByAssociation(associationId);
    }

    // -------------------------------------------------------------------------
    // Lecture par membre
    // -------------------------------------------------------------------------

    @Operation(summary = "Récupérer tous les bureaux d'un membre")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste récupérée"),
            @ApiResponse(responseCode = "404", description = "Membre non trouvé"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @GetMapping(value = "/membre/{memberId}", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public List<BureauDto> getBureauByMembre(
            @Parameter(description = "ID du membre", required = true)
            @PathVariable("memberId") Long memberId) {
        return bureauService.getBureauByMembre(memberId);
    }

    // -------------------------------------------------------------------------
    // Gestion du statut
    // -------------------------------------------------------------------------

    @Operation(summary = "Clôturer un bureau")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Bureau clôturé"),
            @ApiResponse(responseCode = "404", description = "Bureau non trouvé"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @PatchMapping(value = "/{id}/cloture", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public BureauDto cloturerBureau(
            @Parameter(description = "ID du bureau", required = true)
            @PathVariable("id") Long id) {
        return bureauService.cloturerBureau(id);
    }
}

