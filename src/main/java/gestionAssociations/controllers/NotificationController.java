package gestionAssociations.controllers;

import gestionAssociations.dto.NotificationDto;
import gestionAssociations.enums.StatutNotification;
import gestionAssociations.enums.TypeNotification;
import gestionAssociations.services.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springdoc.core.converters.models.PageableAsQueryParam;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/v1/notifications")
@Tag(name = "Notification", description = "Endpoints for managing notifications")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class NotificationController {

    NotificationService notificationService;

    @Operation(summary = "Create a notification")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Notification created"),
            @ApiResponse(responseCode = "400", description = "Invalid request body"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Association, user or member not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public NotificationDto createNotification(@Valid @RequestBody NotificationDto dto) {
        return notificationService.createNotification(dto);
    }

    @Operation(summary = "Get a notification by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Notification found"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Notification not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public NotificationDto getNotificationById(
            @Parameter(description = "Notification ID", required = true)
            @PathVariable Long id) {
        return notificationService.getNotificationById(id);
    }

    @Operation(summary = "Mark a notification as read")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Notification marked as read"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Notification not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PatchMapping(value = "/{id}/read", produces = MediaType.APPLICATION_JSON_VALUE)
    public NotificationDto markAsRead(
            @Parameter(description = "Notification ID", required = true)
            @PathVariable Long id) {
        return notificationService.markAsRead(id);
    }

    @Operation(summary = "Delete a notification")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Notification deleted"),
            @ApiResponse(responseCode = "403", description = "Access denied or deletion forbidden for this notification type"),
            @ApiResponse(responseCode = "404", description = "Notification not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @DeleteMapping(value = "/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteNotification(
            @Parameter(description = "Notification ID", required = true)
            @PathVariable Long id) {
        notificationService.deleteNotification(id);
    }

    @Operation(summary = "List notifications with filters")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "List retrieved"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @PageableAsQueryParam
    public Page<NotificationDto> getNotificationsByFilters(
            @Parameter(description = "Filter by recipient user ID")
            @RequestParam(required = false) Long destinataireId,
            @Parameter(description = "Filter by association ID")
            @RequestParam(required = false) Long associationId,
            @Parameter(description = "Filter by status (NON_LUE, LUE, ARCHIVEE)")
            @RequestParam(required = false) StatutNotification statut,
            @Parameter(description = "Filter by notification type")
            @RequestParam(required = false) TypeNotification typeNotification,
            @Parameter(hidden = true) Pageable pageable) {

        return notificationService.getNotificationsByFilters(
                destinataireId, associationId, statut, typeNotification, pageable);
    }

    @Operation(summary = "Get the latest unread notifications (initial dashboard load)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Notifications retrieved"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping(value = "/latest", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<NotificationDto> getLatestNotifications() {
        return notificationService.getLatestUnreadNotifications(null);
    }

    @Operation(summary = "Poll for new unread notifications since the given date")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "New notifications retrieved"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping(value = "/poll", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<NotificationDto> pollNotifications(
            @Parameter(description = "Last synchronization date (yyyy-MM-dd'T'HH:mm:ss)")
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime lastDate) {
        return notificationService.getLatestUnreadNotifications(lastDate);
    }

    @Operation(summary = "Count unread notifications for the current user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Count retrieved"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping(value = "/count/unread", produces = MediaType.APPLICATION_JSON_VALUE)
    public Long countUnreadNotifications() {
        return notificationService.getNotificationsByFilters(
                        null, null, StatutNotification.NON_LUE, null, Pageable.unpaged())
                .getTotalElements();
    }
}