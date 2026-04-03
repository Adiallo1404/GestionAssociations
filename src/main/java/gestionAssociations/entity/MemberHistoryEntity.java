package gestionAssociations.entity;


import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "member_histories")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = {"member", "association", "modifiePar"})
public class MemberHistoryEntity {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "ancien_statut", length = 20)
    StatutMembre ancienStatut;  // null si c'est une création

    @Enumerated(EnumType.STRING)
    @Column(name = "nouveau_statut", nullable = false, length = 20)
    @NotNull
    StatutMembre nouveauStatut;

    @Column(name = "motif", length = 255)
    String motif;  // raison du changement (ex: "Non-paiement cotisation")

    @Column(name = "date_changement", updatable = false)
    LocalDateTime dateChangement;

    // 🔵 Membre concerné
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "member_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_history_member")
    )
    MemberEntity member;

    // 🔵 Association concernée
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "association_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_history_association")
    )
    AssociationEntity association;

    // 🔵 Qui a fait le changement
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "modifie_par",
            foreignKey = @ForeignKey(name = "fk_history_user")
    )
    UserEntity modifiePar;  // null si changement automatique (scheduler)

    @PrePersist
    public void prePersist() {
        this.dateChangement = LocalDateTime.now();
    }

    public enum StatutMembre {
        ACTIF, INACTIF, ANCIEN, SUSPENDU
    }
}
