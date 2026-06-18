package gestionAssociations.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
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
    private Long id;

    @NotNull
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal montant;

    @Column(name = "devise", length = 10)
    private String devise;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private StatutCotisation statut = StatutCotisation.EN_ATTENTE;

    @Column(name = "periode_debut")
    private LocalDate periodeDebut;

    @Column(name = "periode_fin")
    private LocalDate periodeFin;

    @Column(name = "date_paiement")
    private LocalDateTime datePaiement;

    @Column(name = "date_echeance")
    private LocalDate dateEcheance;

    @Column(name = "montant_penalite", precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal montantPenalite = BigDecimal.ZERO;

    @Column(name = "reference_paiement", length = 100)
    private String referencePaiement;

    @CreatedDate
    @Column(name = "date_creation", updatable = false)
    private LocalDateTime dateCreation;

    // Association the contribution belongs to
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "association_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_cotisation_association"))
    private AssociationEntity association;

    // Member who made the contribution
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_cotisation_member"))
    private MemberEntity member;

    public enum StatutCotisation {
        EN_ATTENTE, PAYEE, EN_RETARD, ANNULEE
    }
}