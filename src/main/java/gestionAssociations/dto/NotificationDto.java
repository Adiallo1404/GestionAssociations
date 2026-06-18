package gestionAssociations.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import gestionAssociations.enums.StatutNotification;
import gestionAssociations.enums.TypeNotification;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationDto {

    private Long id;

    @NotBlank(message = "Title is required")
    private String titre;

    @NotBlank(message = "Message is required")
    private String message;

    @NotNull(message = "Notification type is required")
    private TypeNotification typeNotification;

    // Defaults to NON_LUE on creation — updated via dedicated read/archive endpoints
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private StatutNotification statut;

    // Set automatically by the server on creation — not writable by the client
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private LocalDateTime dateCreation;

    // Set automatically when the notification is marked as read
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private LocalDateTime dateLecture;

    private LocalDateTime dateExpiration;

    private String lienAction;

    // Set by the notification service when the email is actually sent
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Boolean envoyeeParEmail;

    @NotNull(message = "Association ID is required")
    private Long associationId;

    @NotNull(message = "Recipient ID is required")
    private Long destinataireId;

    private Long memberId;
}