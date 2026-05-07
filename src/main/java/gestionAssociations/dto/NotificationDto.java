package gestionAssociations.dto;

import gestionAssociations.entity.NotificationEntity.TypeNotification;
import gestionAssociations.entity.NotificationEntity.StatutNotification;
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

    Long id;

    String titre;

    String message;

    TypeNotification typeNotification;

    StatutNotification statut;

    LocalDateTime dateCreation;

    LocalDateTime dateLecture;

    LocalDateTime dateExpiration;

    String lienAction;

    Boolean envoyeeParEmail;

    Long associationId;

    Long destinataireId;

    Long memberId;
}