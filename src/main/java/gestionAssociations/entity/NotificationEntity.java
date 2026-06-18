package gestionAssociations.entity;

import gestionAssociations.enums.StatutNotification;
import gestionAssociations.enums.TypeNotification;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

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
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @Column(nullable = false, length = 255)
    private String titre;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String message;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_notification", nullable = false, length = 30)
    private TypeNotification typeNotification;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private StatutNotification statut = StatutNotification.NON_LUE;

    // Automatically set by Hibernate on insert; never updated
    @CreationTimestamp
    @Column(name = "date_creation", updatable = false, nullable = false)
    private LocalDateTime dateCreation;

    @Column(name = "date_lecture")
    private LocalDateTime dateLecture;

    @Column(name = "date_expiration")
    private LocalDateTime dateExpiration;

    @Column(name = "lien_action", length = 500)
    private String lienAction;

    @Column(nullable = false)
    @Builder.Default
    private Boolean envoyeeParEmail = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "association_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_notification_association"))
    private AssociationEntity association;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "destinataire_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_notification_user"))
    private UserEntity destinataire;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id",
            foreignKey = @ForeignKey(name = "fk_notification_member"))
    private MemberEntity member;
}