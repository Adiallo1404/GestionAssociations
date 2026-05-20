package gestionAssociations.entity;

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

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = {"projet"})
@EntityListeners(AuditingEntityListener.class)
@Table(name = "depenses_projet")
public class DepenseProjetEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    Long id;

    @NotBlank
    @Column(nullable = false)
    String libelle;

    @NotNull
    @Column(nullable = false, precision = 15, scale = 2)
    BigDecimal montant;

    @Column(name = "date_depense")
    LocalDate dateDepense;

    @Column(length = 500)
    String description;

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