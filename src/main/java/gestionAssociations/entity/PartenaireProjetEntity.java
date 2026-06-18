package gestionAssociations.entity;

import gestionAssociations.enums.TypePartenaire;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "partenaires_projet")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = {"projet"})
public class PartenaireProjetEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @Column(nullable = false)
    private String nom;

    @Enumerated(EnumType.STRING)
    @Column(length = 50)
    private TypePartenaire type;

    @Column(length = 500)
    private String description;

    @Column(length = 150)
    private String contact;

    // Automatically set by Hibernate on insert; never updated
    @CreationTimestamp
    @Column(name = "date_creation", updatable = false, nullable = false)
    private LocalDateTime dateCreation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "projet_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_partenaire_projet"))
    private ProjetEntity projet;
}