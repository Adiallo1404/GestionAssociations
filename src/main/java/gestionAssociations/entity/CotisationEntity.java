package gestionAssociations.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@EntityListeners(AuditingEntityListener.class)
@Builder
@Table(name = "cotisations")
@ToString(exclude = {"association", "member"})
public class CotisationEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    Long id;

    @NotNull
    @Column(nullable = false, precision = 10, scale = 2)
    BigDecimal montant;

    @Column(name = "devise", length = 10)
    String devise;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    StatutCotisation statut = StatutCotisation.EN_ATTENTE;

    @Column(name = "periode_debut")
    LocalDate periodeDebut;

    @Column(name = "periode_fin")
    LocalDate periodeFin;

    @Column(name = "date_paiement")
    LocalDateTime datePaiement;

    @Column(name = "date_echeance")
    LocalDate dateEcheance;

    @Column(name = "montant_penalite", precision = 10, scale = 2)
    @Builder.Default
    BigDecimal montantPenalite = BigDecimal.ZERO;

    @Column(name = "reference_paiement", length = 100)
    String referencePaiement;

    @Column(name = "date_creation", updatable = false)
    LocalDateTime dateCreation;

    // 🔵 Association
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "association_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_cotisation_association"))
    AssociationEntity association;

    // 🔵 Member
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_cotisation_member"))
    MemberEntity member;

    @PrePersist
    public void prePersist() {
        this.dateCreation = LocalDateTime.now();
    }

    public enum StatutCotisation {
        EN_ATTENTE, PAYEE, EN_RETARD, ANNULEE
    }

}
