package gestionAssociations.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;


@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@EntityListeners(AuditingEntityListener.class)
@Builder
@Table(name = "cotisation_configs")
public class CotisationConfigEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @NotNull(message = "Default amount is required")
    @DecimalMin("0.00")
    @Column(name = "montant_defaut", nullable = false, precision = 10, scale = 2)
    private BigDecimal montantDefaut;

    @Enumerated(EnumType.STRING)
    @Column(name = "periodicite", nullable = false, length = 20)
    @Builder.Default
    private Periodicite periodicite = Periodicite.MENSUELLE;

    @Min(1) @Max(31)
    @Column(name = "jour_limite_paiement")
    private Integer jourLimitePaiement;

    @DecimalMin("0.00")
    @Column(name = "penalite_retard", precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal penaliteRetard = BigDecimal.ZERO;

    @Column(name = "delai_rappel_jours")
    @Builder.Default
    private Integer delaiRappelJours = 3;

    @CreatedDate
    @Column(name = "date_creation", updatable = false)
    private LocalDateTime dateCreation;

    @LastModifiedDate
    @Column(name = "date_modification")
    private LocalDateTime dateModification;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "association_id",
            nullable = false,
            unique = true,
            foreignKey = @ForeignKey(name = "fk_config_association")
    )
    private AssociationEntity association;

    public enum Periodicite {
        MENSUELLE, TRIMESTRIELLE, SEMESTRIELLE, ANNUELLE
    }
}
