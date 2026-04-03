package gestionAssociations.entity;


import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "liens_partage")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = {"document", "creePar"})
public class LienPartageEntity {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    Long id;

    @NotBlank(message = "Le token est obligatoire")
    @Column(nullable = false, unique = true, length = 255)
    String token;

    @NotNull(message = "La date d'expiration est obligatoire")
    @Column(name = "date_expiration", nullable = false)
    LocalDateTime dateExpiration;

    @Column(name = "date_creation", updatable = false)
    LocalDateTime dateCreation;

    @Column(name = "date_utilisation")
    LocalDateTime dateUtilisation;

    @Column(name = "nombre_acces_max")
    @Builder.Default
    Integer nombreAccesMax = 1;

    @Column(name = "nombre_acces_actuel")
    @Builder.Default
    Integer nombreAccesActuel = 0;

    @Column(nullable = false)
    @Builder.Default
    Boolean actif = true;

    // 🔵 Document concerné
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "document_id", nullable = false, foreignKey = @ForeignKey(name = "fk_lien_document"))
    DocumentEntity document;

    // 🔵 Créé par quel utilisateur
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cree_par", foreignKey = @ForeignKey(name = "fk_lien_user"))
    UserEntity creePar;

    @PrePersist
    public void prePersist() {
        this.dateCreation = LocalDateTime.now();
    }

    // 🔵 Vérifie si le lien est encore valide
    public boolean isValide() {
        return actif
                && LocalDateTime.now().isBefore(dateExpiration)
                && (nombreAccesMax == null || nombreAccesActuel < nombreAccesMax);
    }
}
