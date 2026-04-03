package gestionAssociations.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "notifications")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = {"association", "destinataire", "member"})

public class NotificationEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.TABLE , generator = "NotificationGen" )
    @EqualsAndHashCode.Include
    Long id;

    @NotBlank(message = "Le titre est obligatoire")
    @Column(nullable = false, length = 255)
    String titre;

    @NotBlank(message = "Le message est obligatoire")
    @Column(nullable = false, columnDefinition = "TEXT")
    String message;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_notification", nullable = false, length = 30)
    @NotNull
    TypeNotification typeNotification;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    StatutNotification statut = StatutNotification.NON_LUE;

    @Column(name = "date_creation", updatable = false)
    LocalDateTime dateCreation;

    @Column(name = "date_lecture")
    LocalDateTime dateLecture;  // null tant que non lue

    @Column(name = "date_expiration")
    LocalDateTime dateExpiration;  // null = pas d'expiration

    @Column(name = "lien_action", length = 500)
    String lienAction;  // ex: "/cotisations/123" pour rediriger au clic

    @Column(nullable = false)
    @Builder.Default
    Boolean envoyeeParEmail = false;  // true si une relance email a aussi été envoyée

    // 🔵 Association concernée
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "association_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_notification_association")
    )
    AssociationEntity association;

    // 🔵 Destinataire (UserEntity)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "destinataire_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_notification_user")
    )
    UserEntity destinataire;

    // 🔵 Membre concerné (optionnel)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "member_id",
            foreignKey = @ForeignKey(name = "fk_notification_member")
    )
    MemberEntity member;  // null si notification générale

    @PrePersist
    public void prePersist() {
        this.dateCreation = LocalDateTime.now();
    }

    public enum TypeNotification {
        RELANCE_COTISATION,
        COTISATION_PAYEE,
        NOUVEAU_MEMBRE,
        CHANGEMENT_STATUT,
        DOCUMENT_PARTAGE,
        RAPPEL_ECHEANCE,
        INFORMATION_GENERALE
    }

    public enum StatutNotification {
        NON_LUE, LUE, ARCHIVEE
    }
}
