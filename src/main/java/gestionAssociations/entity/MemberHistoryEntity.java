package gestionAssociations.entity;

import gestionAssociations.enums.StatutMembre;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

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
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "ancien_statut", length = 20)
    private StatutMembre ancienStatut;

    @Enumerated(EnumType.STRING)
    @Column(name = "nouveau_statut", nullable = false, length = 20)
    private StatutMembre nouveauStatut;

    @Column(length = 255)
    private String motif;

    // Automatically set by Hibernate on insert; never updated
    @CreationTimestamp
    @Column(name = "date_changement", updatable = false, nullable = false)
    private LocalDateTime dateChangement;

    // Member whose status changed
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_history_member"))
    private MemberEntity member;

    // Association in which the change occurred
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "association_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_history_association"))
    private AssociationEntity association;

    // User who triggered the change; null if the change was automatic (scheduler)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "modifie_par",
            foreignKey = @ForeignKey(name = "fk_history_user"))
    private UserEntity modifiePar;
}