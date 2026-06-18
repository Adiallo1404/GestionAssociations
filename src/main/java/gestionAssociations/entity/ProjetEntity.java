package gestionAssociations.entity;

import gestionAssociations.enums.StatutProjet;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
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
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = {"association", "chefDeProjet", "depenses", "partenaires"})
@EntityListeners(AuditingEntityListener.class)
@Table(name = "projets")
public class ProjetEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @NotBlank
    @Column(nullable = false)
    private String nom;

    @Column(length = 1000)
    private String description;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutProjet statut;

    @Column(name = "date_debut")
    private LocalDate dateDebut;

    @Column(name = "date_fin")
    private LocalDate dateFin;

    @Column(precision = 15, scale = 2)
    private BigDecimal budget;

    @Column(length = 10)
    private String devise;

    @CreatedDate
    @Column(name = "date_creation", updatable = false)
    private LocalDateTime dateCreation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "association_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_projet_association")
    )
    private AssociationEntity association;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "chef_projet_id",
            foreignKey = @ForeignKey(name = "fk_projet_chef")
    )
    private MemberEntity chefDeProjet;

    @Builder.Default
    @OneToMany(mappedBy = "projet", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DepenseProjetEntity> depenses = new ArrayList<>();

    @Builder.Default
    @OneToMany(mappedBy = "projet", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PartenaireProjetEntity> partenaires = new ArrayList<>();
}