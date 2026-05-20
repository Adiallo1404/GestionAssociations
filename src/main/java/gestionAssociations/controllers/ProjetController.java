package gestionAssociations.controllers;

import gestionAssociations.dto.DepenseProjetDto;
import gestionAssociations.dto.PartenaireProjetDto;
import gestionAssociations.dto.ProjetDto;
import gestionAssociations.dto.filter.ProjetFilter;
import gestionAssociations.enums.StatutProjet;
import gestionAssociations.services.ProjetService;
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

import java.util.List;

@RestController
@RequestMapping("/v1/projets")
@Tag(name = "Projet Controller", description = "Endpoints pour gérer les projets, dépenses et partenaires")
@RequiredArgsConstructor
public class ProjetController {

    final ProjetService projetService;

    // ── Projets ──────────────────────────────────────────────────────────────

    @Operation(summary = "Créer un projet")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Projet créé"),
            @ApiResponse(responseCode = "400", description = "Requête invalide"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public ProjetDto createProjet(@Valid @RequestBody ProjetDto dto) {
        return projetService.createProjet(dto);
    }

    @Operation(summary = "Mettre à jour un projet")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Projet mis à jour"),
            @ApiResponse(responseCode = "404", description = "Projet non trouvé"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public ProjetDto updateProjet(
            @Parameter(description = "ID du projet", required = true)
            @PathVariable("id") Long id,
            @Valid @RequestBody ProjetDto dto) {
        return projetService.updateProjet(id, dto);
    }

    @Operation(summary = "Récupérer un projet par ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Projet trouvé"),
            @ApiResponse(responseCode = "404", description = "Projet non trouvé"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public ProjetDto getProjetById(
            @Parameter(description = "ID du projet", required = true)
            @PathVariable("id") Long id) {
        return projetService.getProjetById(id);
    }

    @Operation(summary = "Supprimer un projet")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Projet supprimé"),
            @ApiResponse(responseCode = "404", description = "Projet non trouvé"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @DeleteMapping(value = "/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProjet(
            @Parameter(description = "ID du projet", required = true)
            @PathVariable("id") Long id) {
        projetService.deleteProjet(id);
    }

    @Operation(summary = "Lister les projets avec filtres")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste récupérée"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @PageableAsQueryParam
    @ResponseStatus(HttpStatus.OK)
    public Page<ProjetDto> getProjetsByFilters(
            @Parameter(description = "Nom du projet")
            @RequestParam(value = "nom", required = false) String nom,
            @Parameter(description = "Statut du projet")
            @RequestParam(value = "statut", required = false) StatutProjet statut,
            @Parameter(description = "ID de l'association")
            @RequestParam(value = "associationId", required = false) Long associationId,
            @Parameter(description = "ID du chef de projet")
            @RequestParam(value = "chefDeProjetId", required = false) Long chefDeProjetId,
            @Parameter(hidden = true) Pageable pageable) {

        ProjetFilter filter = ProjetFilter.builder()
                .nom(nom)
                .statut(statut)
                .associationId(associationId)
                .chefDeProjetId(chefDeProjetId)
                .build();

        return projetService.getProjetsByFilters(filter, pageable);
    }

    // ── Dépenses ─────────────────────────────────────────────────────────────

    @Operation(summary = "Ajouter une dépense à un projet")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Dépense ajoutée"),
            @ApiResponse(responseCode = "404", description = "Projet non trouvé"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @PostMapping(value = "/{projetId}/depenses", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public DepenseProjetDto addDepense(
            @Parameter(description = "ID du projet", required = true)
            @PathVariable("projetId") Long projetId,
            @Valid @RequestBody DepenseProjetDto dto) {
        return projetService.addDepense(projetId, dto);
    }

    @Operation(summary = "Modifier une dépense")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Dépense modifiée"),
            @ApiResponse(responseCode = "404", description = "Dépense non trouvée"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @PutMapping(value = "/depenses/{depenseId}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public DepenseProjetDto updateDepense(
            @Parameter(description = "ID de la dépense", required = true)
            @PathVariable("depenseId") Long depenseId,
            @Valid @RequestBody DepenseProjetDto dto) {
        return projetService.updateDepense(depenseId, dto);
    }

    @Operation(summary = "Supprimer une dépense")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Dépense supprimée"),
            @ApiResponse(responseCode = "404", description = "Dépense non trouvée"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @DeleteMapping(value = "/depenses/{depenseId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteDepense(
            @Parameter(description = "ID de la dépense", required = true)
            @PathVariable("depenseId") Long depenseId) {
        projetService.deleteDepense(depenseId);
    }

    @Operation(summary = "Lister les dépenses d'un projet")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste récupérée"),
            @ApiResponse(responseCode = "404", description = "Projet non trouvé"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @GetMapping(value = "/{projetId}/depenses", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public List<DepenseProjetDto> getDepenses(
            @Parameter(description = "ID du projet", required = true)
            @PathVariable("projetId") Long projetId) {
        return projetService.getDepensesByProjet(projetId);
    }

    // ── Partenaires ──────────────────────────────────────────────────────────

    @Operation(summary = "Ajouter un partenaire à un projet")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Partenaire ajouté"),
            @ApiResponse(responseCode = "404", description = "Projet non trouvé"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @PostMapping(value = "/{projetId}/partenaires", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public PartenaireProjetDto addPartenaire(
            @Parameter(description = "ID du projet", required = true)
            @PathVariable("projetId") Long projetId,
            @Valid @RequestBody PartenaireProjetDto dto) {
        return projetService.addPartenaire(projetId, dto);
    }

    @Operation(summary = "Modifier un partenaire")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Partenaire modifié"),
            @ApiResponse(responseCode = "404", description = "Partenaire non trouvé"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @PutMapping(value = "/partenaires/{partenaireId}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public PartenaireProjetDto updatePartenaire(
            @Parameter(description = "ID du partenaire", required = true)
            @PathVariable("partenaireId") Long partenaireId,
            @Valid @RequestBody PartenaireProjetDto dto) {
        return projetService.updatePartenaire(partenaireId, dto);
    }

    @Operation(summary = "Supprimer un partenaire")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Partenaire supprimé"),
            @ApiResponse(responseCode = "404", description = "Partenaire non trouvé"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @DeleteMapping(value = "/partenaires/{partenaireId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePartenaire(
            @Parameter(description = "ID du partenaire", required = true)
            @PathVariable("partenaireId") Long partenaireId) {
        projetService.deletePartenaire(partenaireId);
    }

    @Operation(summary = "Lister les partenaires d'un projet")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste récupérée"),
            @ApiResponse(responseCode = "404", description = "Projet non trouvé"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @GetMapping(value = "/{projetId}/partenaires", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public List<PartenaireProjetDto> getPartenaires(
            @Parameter(description = "ID du projet", required = true)
            @PathVariable("projetId") Long projetId) {
        return projetService.getPartenairesByProjet(projetId);
    }
}