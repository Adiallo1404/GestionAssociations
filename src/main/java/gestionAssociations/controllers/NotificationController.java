package gestionAssociations.controllers;

import gestionAssociations.dto.NotificationDto;
import gestionAssociations.entity.NotificationEntity;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import gestionAssociations.services.NotificationService;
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
@RequestMapping("/v1/notifications")
@Tag(name = "Notification Controller", description = "Endpoints pour gérer les notifications")
@RequiredArgsConstructor
public class NotificationController {

    final NotificationService notificationService;

    @Operation(summary = "Créer une notification")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Notification créée"),
            @ApiResponse(responseCode = "400", description = "Requête invalide - associationId ou destinataireId manquant"),
            @ApiResponse(responseCode = "404", description = "Association, utilisateur ou membre non trouvé"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public NotificationDto createNotification(
            @Valid @RequestBody NotificationDto dto) {
        return notificationService.createNotification(dto);
    }

    @Operation(summary = "Récupérer une notification par ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Notification trouvée"),
            @ApiResponse(responseCode = "404", description = "Notification non trouvée"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public NotificationDto getNotificationById(
            @Parameter(description = "ID de la notification", required = true)
            @PathVariable("id") Long id) {
        return notificationService.getNotificationById(id);
    }

    @Operation(summary = "Marquer une notification comme lue")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Notification marquée comme lue"),
            @ApiResponse(responseCode = "404", description = "Notification non trouvée"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @PatchMapping(value = "/{id}/read", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public NotificationDto markAsRead(
            @Parameter(description = "ID de la notification", required = true)
            @PathVariable("id") Long id) {
        return notificationService.markAsRead(id);
    }

    @Operation(summary = "Lister les notifications avec filtres")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste récupérée"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @PageableAsQueryParam
    @ResponseStatus(HttpStatus.OK)
    public Page<NotificationDto> getNotificationsByFilters(
            @Parameter(description = "Filtrer par ID du destinataire")
            @RequestParam(value = "destinataireId", required = false) Long destinataireId,
            @Parameter(description = "Filtrer par ID de l'association")
            @RequestParam(value = "associationId", required = false) Long associationId,
            @Parameter(description = "Filtrer par statut : NON_LUE, LUE, ARCHIVEE")
            @RequestParam(value = "statut", required = false) NotificationEntity.StatutNotification statut,
            @Parameter(description = "Filtrer par type : RELANCE_COTISATION, COTISATION_PAYEE, NOUVEAU_MEMBRE, CHANGEMENT_STATUT, DOCUMENT_PARTAGE, RAPPEL_ECHEANCE, INFORMATION_GENERALE")
            @RequestParam(value = "typeNotification", required = false) NotificationEntity.TypeNotification typeNotification,
            @Parameter(hidden = true) Pageable pageable) {
        return notificationService.getNotificationsByFilters(destinataireId, associationId, statut, typeNotification, pageable);
    }

    @Operation(summary = "Supprimer une notification par ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Notification supprimée"),
            @ApiResponse(responseCode = "403", description = "Suppression interdite - notification de type RAPPEL_ECHEANCE"),
            @ApiResponse(responseCode = "404", description = "Notification non trouvée"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @DeleteMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public NotificationDto deleteNotification(
            @Parameter(description = "ID de la notification", required = true)
            @PathVariable("id") Long id) {
        return notificationService.deleteNotification(id);
    }
}
