package gestionAssociations.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "emails_envoyes")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = {"association"})
public class EmailEnvoyeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    Long id;

    @Column(name = "nom_expediteur", length = 100)
    String nomExpediteur;

    @NotBlank
    @Email
    @Column(nullable = false)
    String destinataire;

    @NotBlank
    @Column(nullable = false, length = 255)
    String sujet;

    @Column(columnDefinition = "TEXT")
    String contenu;

    @Column(name = "date_envoi", updatable = false)
    LocalDateTime dateEnvoi;

    @Column(name = "statut_envoi", length = 20)
    String statutEnvoi; // "SUCCES" ou "ECHEC"

    // 🔵 Relation avec l'association
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "association_id", foreignKey = @ForeignKey(name = "fk_email_association"))
    AssociationEntity association;

    @PrePersist
    public void prePersist() {
        this.dateEnvoi = LocalDateTime.now();
    }
}
