package gestionAssociations.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "emails_envoyes")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = {"association"})
@EntityListeners(AuditingEntityListener.class)
public class EmailEnvoyeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @Column(name = "nom_expediteur", length = 100)
    private String nomExpediteur;

    @NotBlank
    @Email
    @Column(nullable = false)
    private String destinataire;

    @NotBlank
    @Column(nullable = false, length = 255)
    private String sujet;

    @Column(columnDefinition = "TEXT")
    private String contenu;

    @CreatedDate
    @Column(name = "date_envoi", updatable = false)
    private LocalDateTime dateEnvoi;

    @Column(name = "statut_envoi", length = 20)
    private String statutEnvoi;

    // Association the email was sent from
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "association_id",
            foreignKey = @ForeignKey(name = "fk_email_association"))
    private AssociationEntity association;
}