package gestionAssociations.entity;

import gestionAssociations.enums.StatutProjet;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = {"association", "chefDeProjet", "depenses", "partenaires"})
@EntityListeners(AuditingEntityListener.class)
@Table(name = "projets")
public class ProjetEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    Long id;

    @NotBlank
    @Column(nullable = false)
    String nom;

    @Column(length = 1000)
    String description;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    StatutProjet statut;

    @Column(name = "date_debut")
    LocalDate dateDebut;

    @Column(name = "date_fin")
    LocalDate dateFin;

    @Column(precision = 15, scale = 2)
    BigDecimal budget;

    @Column(length = 10)
    String devise;

    @Column(name = "date_creation", updatable = false)
    LocalDateTime dateCreation;

    // 🔵 ASSOCIATION
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "association_id", nullable = false)
    AssociationEntity association;

    // 🔵 CHEF DE PROJET (membre de l'association)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chef_projet_id")
    MemberEntity chefDeProjet;

    // 🔵 DEPENSES
    @OneToMany(mappedBy = "projet", cascade = CascadeType.ALL, orphanRemoval = true)
    List<DepenseProjetEntity> depenses = new ArrayList<>();

    // 🔵 PARTENAIRES
    @OneToMany(mappedBy = "projet", cascade = CascadeType.ALL, orphanRemoval = true)
    List<PartenaireProjetEntity> partenaires = new ArrayList<>();

    @PrePersist
    public void prePersist() {
        this.dateCreation = LocalDateTime.now();
    }
}