package gestionAssociations.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;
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
    Long id;

    @NotNull(message = "Le montant par défaut est obligatoire")
    @Column(name = "montant_defaut", nullable = false, precision = 10, scale = 2)
    BigDecimal montantDefaut;

    @Enumerated(EnumType.STRING)
    @Column(name = "periodicite", nullable = false, length = 20)
    @Builder.Default
    Periodicite periodicite = Periodicite.MENSUELLE;

    @Column(name = "jour_limite_paiement")
    Integer jourLimitePaiement; // ex: 15 → payer avant le 15 du mois

    @Column(name = "penalite_retard", precision = 10, scale = 2)
    @Builder.Default
    BigDecimal penaliteRetard = BigDecimal.ZERO;

    @Column(name = "delai_rappel_jours")
    @Builder.Default
    Integer delaiRappelJours = 3; // envoyer rappel X jours avant échéance

    @Column(name = "date_creation", updatable = false)
    LocalDateTime dateCreation;

    @Column(name = "date_modification")
    LocalDateTime dateModification;

    // 🔵 OneToOne vers AssociationEntity
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "association_id", nullable = false, unique = true, foreignKey = @ForeignKey(name = "fk_config_association")
    )
    AssociationEntity association;

    @PrePersist
    public void prePersist() {
        this.dateCreation = LocalDateTime.now();
    }

    @PreUpdate
    public void preUpdate() {
        this.dateModification = LocalDateTime.now();
    }

    public enum Periodicite {
        MENSUELLE, TRIMESTRIELLE, SEMESTRIELLE, ANNUELLE
    }
}
