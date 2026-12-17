package gestionAssociations.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = {"cotisation", "association"})
@EntityListeners(AuditingEntityListener.class)
@Table(name = "paiements", indexes = { @Index(name = "idx_paiement_association", columnList = "association_id"),
        @Index(name = "idx_paiement_cotisation", columnList = "cotisation_id"),
        @Index(name = "idx_paiement_date", columnList = "date_paiement")}, uniqueConstraints = {@UniqueConstraint(name = "uk_paiement_association_reference", columnNames = {"association_id", "reference_paiement"}) })
public class PaiementEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @NotNull
    @DecimalMin(value = "0", inclusive = false)
    @Column(name = "montant_original", nullable = false,
            precision = 19, scale = 4, updatable = false)
    private BigDecimal montantOriginal;

    @NotNull
    @Pattern(regexp = "^[A-Z]{3}$")
    @Column(name = "devise_originale", nullable = false,
            length = 3, updatable = false)
    private String deviseOriginale;

    @NotNull
    @Pattern(regexp = "^[A-Z]{3}$")
    @Column(name = "devise_reference", nullable = false,
            length = 3, updatable = false)
    private String deviseReference;

    @NotNull
    @DecimalMin(value = "0", inclusive = false)
    @Column(name = "taux_change", nullable = false,
            precision = 24, scale = 12, updatable = false)
    private BigDecimal tauxChange;

    @NotNull
    @DecimalMin("0")
    @Column(name = "montant_converti", nullable = false,
            precision = 19, scale = 4, updatable = false)
    private BigDecimal montantConverti;

    // Transfer fees expressed in the reference currency.
    @NotNull
    @DecimalMin("0")
    @Builder.Default
    @Column(name = "frais_transfert", nullable = false,
            precision = 19, scale = 4, updatable = false)
    private BigDecimal fraisTransfert = BigDecimal.ZERO;

    @NotNull
    @DecimalMin("0")
    @Column(name = "montant_net_recu", nullable = false,
            precision = 19, scale = 4, updatable = false)
    private BigDecimal montantNetRecu;

    // Amount allocated to the contribution in its own currency.
    @NotNull
    @DecimalMin(value = "0", inclusive = false)
    @Column(name = "montant_impute", nullable = false,
            precision = 19, scale = 4, updatable = false)
    private BigDecimal montantImpute;

    @NotNull
    @Pattern(regexp = "^[A-Z]{3}$")
    @Column(name = "devise_cotisation", nullable = false,
            length = 3, updatable = false)
    private String deviseCotisation;

    @Column(name = "reference_paiement", length = 100,
            nullable = false, updatable = false)
    private String referencePaiement;

    @Column(name = "source_taux", length = 100,
            nullable = false, updatable = false)
    private String sourceTaux;

    @NotNull
    @Column(name = "date_paiement", nullable = false,
            updatable = false)
    private LocalDateTime datePaiement;

    @CreatedDate
    @Column(name = "date_creation", nullable = false,
            updatable = false)
    private LocalDateTime dateCreation;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "cotisation_id",
            nullable = false,
            updatable = false,
            foreignKey = @ForeignKey(
                    name = "fk_paiement_cotisation"
            )
    )
    private CotisationEntity cotisation;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "association_id",
            nullable = false,
            updatable = false,
            foreignKey = @ForeignKey(
                    name = "fk_paiement_association"
            )
    )
    private AssociationEntity association;
}