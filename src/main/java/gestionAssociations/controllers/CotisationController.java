package gestionAssociations.controllers;

import gestionAssociations.dto.CotisationDto;
import gestionAssociations.dto.MembreCotisationStatusDto;
import gestionAssociations.dto.filter.CotisationFilter;
import gestionAssociations.services.CotisationService;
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

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/v1/cotisations")
@Tag(name = "Cotisation Controller", description = "Endpoints pour gérer les cotisations")
@RequiredArgsConstructor
public class CotisationController {

    final CotisationService cotisationService;

    @Operation(summary = "Créer une cotisation", description = "Crée une cotisation pour un membre")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Cotisation créée"),
            @ApiResponse(responseCode = "400", description = "Requête invalide"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public CotisationDto createCotisation(@Valid @RequestBody CotisationDto dto) {
        return cotisationService.createCotisation(dto);
    }

    @Operation(summary = "Mettre à jour une cotisation", description = "Met à jour une cotisation existante")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cotisation mise à jour"),
            @ApiResponse(responseCode = "400", description = "Requête invalide"),
            @ApiResponse(responseCode = "404", description = "Cotisation non trouvée"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public CotisationDto updateCotisation(
            @Parameter(description = "ID de la cotisation", required = true)
            @PathVariable("id") Long id,
            @Valid @RequestBody CotisationDto dto) {
        return cotisationService.updateCotisation(id, dto);
    }

    @Operation(summary = "Récupérer une cotisation par ID", description = "Récupère les détails d'une cotisation")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cotisation trouvée"),
            @ApiResponse(responseCode = "404", description = "Cotisation non trouvée"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public CotisationDto getCotisationById(
            @Parameter(description = "ID de la cotisation", required = true)
            @PathVariable("id") Long id) {
        return cotisationService.getCotisationById(id);
    }

    @Operation(summary = "Supprimer une cotisation", description = "Supprime une cotisation par ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Cotisation supprimée"),
            @ApiResponse(responseCode = "404", description = "Cotisation non trouvée"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @DeleteMapping(value = "/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCotisation(
            @Parameter(description = "ID de la cotisation", required = true)
            @PathVariable("id") Long id) {
        cotisationService.deleteCotisation(id);
    }

    @Operation(summary = "Lister les cotisations avec filtres", description = "Récupère une liste paginée de cotisations selon plusieurs critères")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste récupérée"),
            @ApiResponse(responseCode = "400", description = "Requête invalide"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @PageableAsQueryParam
    @ResponseStatus(HttpStatus.OK)
    public Page<CotisationDto> getCotisationsByFilters(
            @Parameter(description = "Statut de la cotisation") @RequestParam(value = "statut", required = false) String statut,
            @Parameter(description = "Début de la période") @RequestParam(value = "periodeDebut", required = false) LocalDate periodeDebut,
            @Parameter(description = "Fin de la période") @RequestParam(value = "periodeFin", required = false) LocalDate periodeFin,
            @Parameter(description = "Date d'échéance") @RequestParam(value = "dateEcheance", required = false) LocalDate dateEcheance,
            @Parameter(description = "Date de paiement") @RequestParam(value = "datePaiement", required = false) LocalDateTime datePaiement,
            @Parameter(description = "Montant minimum") @RequestParam(value = "montantMin", required = false) BigDecimal montantMin,
            @Parameter(description = "Montant maximum") @RequestParam(value = "montantMax", required = false) BigDecimal montantMax,
            @Parameter(description = "ID de l'association") @RequestParam(value = "associationId", required = false) Long associationId,
            @Parameter(description = "ID du membre") @RequestParam(value = "memberId", required = false) Long memberId,
            @Parameter(hidden = true) Pageable pageable
    ) {
        CotisationFilter filter = CotisationFilter.builder()
                .statut(statut != null ? Enum.valueOf(gestionAssociations.entity.CotisationEntity.StatutCotisation.class, statut) : null)
                .periodeDebut(periodeDebut)
                .periodeFin(periodeFin)
                .dateEcheance(dateEcheance)
                .datePaiement(datePaiement)
                .montantMin(montantMin)
                .montantMax(montantMax)
                .associationId(associationId)
                .memberId(memberId)
                .build();

        return cotisationService.getCotisationsByFilters(filter, pageable);
    }

    // ✅ NOUVEAU — Suivi individuel : tous les membres avec leur statut de cotisation
    @Operation(
            summary = "Suivi individuel des cotisations",
            description = "Réservé ADMIN/SUPER_ADMIN — liste tous les membres avec leur statut de cotisation sur une période"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Suivi récupéré"),
            @ApiResponse(responseCode = "400", description = "Paramètres invalides"),
            @ApiResponse(responseCode = "403", description = "Accès refusé"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @GetMapping(value = "/suivi", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public List<MembreCotisationStatusDto> getSuiviCotisations(
            @Parameter(description = "ID de l'association", required = true)
            @RequestParam Long associationId,
            @Parameter(description = "Début de la période", required = true)
            @RequestParam LocalDate debut,
            @Parameter(description = "Fin de la période", required = true)
            @RequestParam LocalDate fin) {
        return cotisationService.getSuiviCotisationsParAssociation(associationId, debut, fin);
    }

    // ✅ NOUVEAU — Membres sans cotisation PAYEE sur la période
    @Operation(
            summary = "Membres non cotisants",
            description = "Réservé ADMIN/SUPER_ADMIN — liste les membres sans cotisation PAYEE sur la période donnée"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste récupérée"),
            @ApiResponse(responseCode = "400", description = "Paramètres invalides"),
            @ApiResponse(responseCode = "403", description = "Accès refusé"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @GetMapping(value = "/non-cotisants", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public List<MembreCotisationStatusDto> getMembresNonCotisants(
            @Parameter(description = "ID de l'association", required = true)
            @RequestParam Long associationId,
            @Parameter(description = "Début de la période", required = true)
            @RequestParam LocalDate debut,
            @Parameter(description = "Fin de la période", required = true)
            @RequestParam LocalDate fin) {
        return cotisationService.getMembresNonCotisants(associationId, debut, fin);
    }
}