package gestionAssociations.controllers;

import gestionAssociations.dto.MemberHistoryDto;
import gestionAssociations.entity.MemberHistoryEntity;
import gestionAssociations.services.MemberHistoryService;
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
@RequestMapping("/v1/member-histories")
@Tag(name = "MemberHistory Controller", description = "Endpoints pour gérer l'historique des membres")
@RequiredArgsConstructor
public class MemberHistoryController {

    final MemberHistoryService memberHistoryService;

    @Operation(summary = "Créer un historique de membre")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Historique créé"),
            @ApiResponse(responseCode = "400", description = "Requête invalide - memberId, associationId ou nouveauStatut manquant"),
            @ApiResponse(responseCode = "404", description = "Membre, association ou utilisateur non trouvé"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public MemberHistoryDto createHistory(
            @Valid @RequestBody MemberHistoryDto dto) {
        return memberHistoryService.createHistory(dto);
    }

    @Operation(summary = "Récupérer un historique par ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Historique trouvé"),
            @ApiResponse(responseCode = "404", description = "Historique non trouvé"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public MemberHistoryDto getHistoryById(
            @Parameter(description = "ID de l'historique", required = true)
            @PathVariable("id") Long id) {
        return memberHistoryService.getHistoryById(id);
    }

    @Operation(summary = "Lister les historiques avec filtres")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste récupérée"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @PageableAsQueryParam
    @ResponseStatus(HttpStatus.OK)
    public Page<MemberHistoryDto> getHistoriesByFilters(
            @Parameter(description = "Filtrer par ID du membre")
            @RequestParam(value = "memberId", required = false) Long memberId,
            @Parameter(description = "Filtrer par ID de l'association")
            @RequestParam(value = "associationId", required = false) Long associationId,
            @Parameter(description = "Filtrer par nouveau statut : ACTIF, INACTIF, ANCIEN, SUSPENDU")
            @RequestParam(value = "nouveauStatut", required = false) MemberHistoryEntity.StatutMembre nouveauStatut,
            @Parameter(description = "Filtrer par ID du modificateur")
            @RequestParam(value = "modifieParId", required = false) Long modifieParId,
            @Parameter(hidden = true) Pageable pageable) {
        return memberHistoryService.getHistoriesByFilters(memberId, associationId, nouveauStatut, modifieParId, pageable);
    }

    @Operation(summary = "Supprimer un historique par ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Historique supprimé"),
            @ApiResponse(responseCode = "404", description = "Historique non trouvé"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @DeleteMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public MemberHistoryDto deleteHistory(
            @Parameter(description = "ID de l'historique", required = true)
            @PathVariable("id") Long id) {
        return memberHistoryService.deleteHistory(id);
    }
}
