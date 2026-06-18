package gestionAssociations.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "liens_partage")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = {"document", "creePar"})
@EntityListeners(AuditingEntityListener.class)
public class LienPartageEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @NotBlank(message = "Token is required")
    @Column(nullable = false, unique = true, length = 255)
    private String token;

    @NotNull(message = "Expiration date is required")
    @Column(name = "date_expiration", nullable = false)
    private LocalDateTime dateExpiration;

    @CreatedDate
    @Column(name = "date_creation", updatable = false)
    private LocalDateTime dateCreation;

    @Column(name = "date_utilisation")
    private LocalDateTime dateUtilisation;

    @Min(1)
    @Column(name = "nombre_acces_max")
    @Builder.Default
    private Integer nombreAccesMax = 1;

    @Column(name = "nombre_acces_actuel")
    @Builder.Default
    private Integer nombreAccesActuel = 0;

    @Column(nullable = false)
    @Builder.Default
    private Boolean actif = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "document_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_lien_document"))
    private DocumentEntity document;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cree_par",
            foreignKey = @ForeignKey(name = "fk_lien_user"))
    private UserEntity creePar;

    // Returns true if the link is still active, not expired, and within access limits
    public boolean isValid() {
        return actif
                && LocalDateTime.now().isBefore(dateExpiration)
                && (nombreAccesMax == null || nombreAccesActuel < nombreAccesMax);
    }
}