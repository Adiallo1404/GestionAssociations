package gestionAssociations.entity;

import gestionAssociations.enums.TypePartenaire;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = {"projet"})
@EntityListeners(AuditingEntityListener.class)
@Table(name = "partenaires_projet")
public class PartenaireProjetEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    Long id;

    @NotBlank
    @Column(nullable = false)
    String nom;

    @Enumerated(EnumType.STRING)
    @Column(length = 50)
    TypePartenaire type;

    @Column(length = 500)
    String description;

    @Column(length = 150)
    String contact;

    @Column(name = "date_creation", updatable = false)
    LocalDateTime dateCreation;

    // 🔵 PROJET
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "projet_id", nullable = false)
    ProjetEntity projet;

    @PrePersist
    public void prePersist() {
        this.dateCreation = LocalDateTime.now();
    }
}