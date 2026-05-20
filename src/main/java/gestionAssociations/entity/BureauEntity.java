package gestionAssociations.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@EntityListeners(AuditingEntityListener.class)
@Table(name = "bureaux")
public class BureauEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    Long id;

    @NotBlank
    @Column(nullable = false)
    String poste;

    @Column(length = 500)
    String description;

    @NotNull
    @Column(name = "date_debut", nullable = false)
    LocalDate dateDebut;

    @Column(name = "date_fin")
    LocalDate dateFin; // null = en cours

    @Column(nullable = false)
    boolean actif = true;

    @Column(name = "date_creation", updatable = false)
    LocalDateTime dateCreation;

    // 🔵 ASSOCIATION
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "association_id", nullable = false)
    AssociationEntity association;

    // 🔵 MEMBRE
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", nullable = false)
    MemberEntity member;

    @PrePersist
    public void prePersist() {
        this.dateCreation = LocalDateTime.now();
    }

}
