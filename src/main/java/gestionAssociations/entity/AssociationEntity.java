package gestionAssociations.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@EntityListeners(AuditingEntityListener.class)
@Table(name = "associations")
public class AssociationEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @NotBlank
    @Column(nullable = false)
    private String name;

    @Column(length = 255)
    private String description;

    @Column(length = 150)
    private String city;

    // Reference currency used for financial consolidation.
    @Pattern(
            regexp = "^[A-Z]{3}$",
            message = "Reference currency must be a three-letter currency code"
    )
    @Column(name = "reference_currency", length = 3)
    private String referenceCurrency;

    // Optional parent association; no implicit access inheritance.
    @Column(name = "parent_association_id")
    private Long parentAssociationId;

    @CreatedDate
    @Column(name = "date_creation", updatable = false)
    private LocalDateTime dateCreation;

    // User-association roles
    @OneToMany(
            mappedBy = "association",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<UserAssociationRoleEntity> userAssociationRoles =
            new ArrayList<>();

    @OneToMany(
            mappedBy = "association",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<MemberEntity> members = new ArrayList<>();

    // Member history
    @OneToMany(
            mappedBy = "association",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<MemberHistoryEntity> memberHistories =
            new ArrayList<>();

    // Contributions
    @OneToMany(
            mappedBy = "association",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<CotisationEntity> cotisations =
            new ArrayList<>();

    // Documents
    @OneToMany(
            mappedBy = "association",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<DocumentEntity> documents =
            new ArrayList<>();

    // Contribution configuration
    @OneToOne(
            mappedBy = "association",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY
    )
    private CotisationConfigEntity cotisationConfig;

    // Notifications
    @OneToMany(
            mappedBy = "association",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<NotificationEntity> notifications =
            new ArrayList<>();

    // Sent emails
    @OneToMany(
            mappedBy = "association",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<EmailEnvoyeEntity> emailsEnvoyes =
            new ArrayList<>();

    @OneToMany(
            mappedBy = "association",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<BureauEntity> bureaux = new ArrayList<>();

    @OneToMany(
            mappedBy = "association",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<ProjetEntity> projets = new ArrayList<>();
}