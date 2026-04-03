package gestionAssociations.controllers;

import gestionAssociations.dto.LienPartageDto;
import gestionAssociations.services.LienPartageService;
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
@RequestMapping("/v1/liens-partage")
@Tag(name = "LienPartage Controller", description = "Endpoints pour gérer les liens de partage")
@RequiredArgsConstructor
public class LienPartageController {

    final LienPartageService lienPartageService;

    @Operation(summary = "Créer un lien de partage")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Lien créé"),
            @ApiResponse(responseCode = "400", description = "Requête invalide ou token déjà existant"),
            @ApiResponse(responseCode = "404", description = "Document ou utilisateur non trouvé"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public LienPartageDto createLien(
            @Valid @RequestBody LienPartageDto dto) {
        return lienPartageService.createLien(dto);
    }

    @Operation(summary = "Récupérer un lien de partage par ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lien trouvé"),
            @ApiResponse(responseCode = "404", description = "Lien non trouvé"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public LienPartageDto getLienById(
            @Parameter(description = "ID du lien de partage", required = true)
            @PathVariable("id") Long id) {
        return lienPartageService.getLienById(id);
    }

    @Operation(summary = "Récupérer un lien de partage par token")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lien trouvé"),
            @ApiResponse(responseCode = "404", description = "Lien non trouvé"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @GetMapping(value = "/token/{token}", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public LienPartageDto getLienByToken(
            @Parameter(description = "Token du lien de partage", required = true)
            @PathVariable("token") String token) {
        return lienPartageService.getLienByToken(token);
    }

    @Operation(summary = "Lister les liens de partage avec filtres")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste récupérée"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @PageableAsQueryParam
    @ResponseStatus(HttpStatus.OK)
    public Page<LienPartageDto> getLiensByFilters(
            @Parameter(description = "Filtrer par ID du document")
            @RequestParam(value = "documentId", required = false) Long documentId,
            @Parameter(description = "Filtrer par ID du créateur")
            @RequestParam(value = "creeParId", required = false) Long creeParId,
            @Parameter(description = "Filtrer par statut actif")
            @RequestParam(value = "actif", required = false) Boolean actif,
            @Parameter(hidden = true) Pageable pageable) {
        return lienPartageService.getLiensByFilters(documentId, creeParId, actif, pageable);
    }

    @Operation(summary = "Supprimer un lien de partage par ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lien supprimé"),
            @ApiResponse(responseCode = "404", description = "Lien non trouvé"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @DeleteMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public LienPartageDto deleteLien(
            @Parameter(description = "ID du lien de partage", required = true)
            @PathVariable("id") Long id) {
        return lienPartageService.deleteLien(id);
    }
}
