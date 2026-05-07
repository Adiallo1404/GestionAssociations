package gestionAssociations.controllers;

import gestionAssociations.dto.NotificationDto;
import gestionAssociations.entity.NotificationEntity;
import gestionAssociations.services.NotificationService;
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

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/v1/notifications")
@Tag(name = "Notification Controller", description = "Endpoints pour gérer les notifications")
@RequiredArgsConstructor
public class NotificationController {

    final NotificationService notificationService;

    // CREATE

    @Operation(summary = "Créer une notification")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Notification créée"),
            @ApiResponse(responseCode = "400", description = "Requête invalide"),
            @ApiResponse(responseCode = "404", description = "Association, utilisateur ou membre non trouvé"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @PostMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public NotificationDto createNotification(@Valid @RequestBody NotificationDto dto) {
        return notificationService.createNotification(dto);
    }

    // GET BY ID

    @Operation(summary = "Récupérer une notification par ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Notification trouvée"),
            @ApiResponse(responseCode = "404", description = "Notification non trouvée"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public NotificationDto getNotificationById(
            @Parameter(description = "ID notification")
            @PathVariable Long id) {
        return notificationService.getNotificationById(id);
    }

    // MARK AS READ

    @Operation(summary = "Marquer une notification comme lue")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Notification marquée comme lue"),
            @ApiResponse(responseCode = "404", description = "Notification non trouvée"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @PatchMapping(value = "/{id}/read", produces = MediaType.APPLICATION_JSON_VALUE)
    public NotificationDto markAsRead(@PathVariable Long id) {
        return notificationService.markAsRead(id);
    }

    // DELETE

    @Operation(summary = "Supprimer une notification")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Notification supprimée"),
            @ApiResponse(responseCode = "403", description = "Suppression interdite"),
            @ApiResponse(responseCode = "404", description = "Notification non trouvée"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @DeleteMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public NotificationDto deleteNotification(@PathVariable Long id) {
        return notificationService.deleteNotification(id);
    }

    // LIST (HISTORIQUE)

    @Operation(summary = "Lister les notifications avec filtres")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste des notifications"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @PageableAsQueryParam
    public Page<NotificationDto> getNotificationsByFilters(
            @RequestParam(required = false) Long destinataireId,
            @RequestParam(required = false) Long associationId,
            @RequestParam(required = false) NotificationEntity.StatutNotification statut,
            @RequestParam(required = false) NotificationEntity.TypeNotification typeNotification,
            Pageable pageable) {

        return notificationService.getNotificationsByFilters(
                destinataireId,
                associationId,
                statut,
                typeNotification,
                pageable
        );
    }

    // POLLING INITIAL (dashboard load)

    @Operation(summary = "Récupérer les dernières notifications non lues")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Notifications récupérées"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @GetMapping(value = "/latest", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<NotificationDto> getLatestNotifications() {
        return notificationService.getLatestUnreadNotifications();
    }

    // POLLING INTELLIGENT (temps réel)

    @Operation(summary = "Polling des nouvelles notifications (temps réel)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Nouvelles notifications récupérées"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @GetMapping(value = "/poll", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<NotificationDto> pollNotifications(
            @Parameter(description = "Dernière date de synchronisation")
            @RequestParam(required = false) LocalDateTime lastDate) {

        return notificationService.getLatestUnreadNotifications(lastDate);
    }

    // COUNT BADGE

    @Operation(summary = "Compter les notifications non lues")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Nombre récupéré"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @GetMapping(value = "/count/unread", produces = MediaType.APPLICATION_JSON_VALUE)
    public Long countUnreadNotifications() {
        return notificationService.getNotificationsByFilters(
                        null,
                        null,
                        NotificationEntity.StatutNotification.NON_LUE,
                        null,
                        Pageable.unpaged()
                )
                .getTotalElements();
    }
}