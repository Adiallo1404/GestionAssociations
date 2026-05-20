package gestionAssociations.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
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
    Long id;

    @NotBlank
    @Column(nullable = false)
    String name;

    @Column(length = 255)
    String description;

    @Column(length = 150)
    String city;

    @Column(name = "date_creation", updatable = false)
    LocalDateTime dateCreation;

    // 🔵 USER ASSOCIATION ROLE
    @OneToMany(mappedBy = "association", cascade = CascadeType.ALL, orphanRemoval = true)
    List<UserAssociationRoleEntity> userAssociationRoles = new ArrayList<>();

    @OneToMany(mappedBy = "association", cascade = CascadeType.ALL, orphanRemoval = true)
    List<MemberEntity> members = new ArrayList<>();

    // 🔵 MEMBER HISTORY
    @OneToMany(mappedBy = "association", cascade = CascadeType.ALL, orphanRemoval = true)
    List<MemberHistoryEntity> memberHistories = new ArrayList<>();

    // 🔵 COTISATIONS
    @OneToMany(mappedBy = "association", cascade = CascadeType.ALL, orphanRemoval = true)
    List<CotisationEntity> cotisations = new ArrayList<>();

    // 🔵 DOCUMENTS
    @OneToMany(mappedBy = "association", cascade = CascadeType.ALL, orphanRemoval = true)
    List<DocumentEntity> documents = new ArrayList<>();

    // 🔵 CONFIG COTISATION (1-1)
    @OneToOne(mappedBy = "association", cascade = CascadeType.ALL, orphanRemoval = true)
    CotisationConfigEntity cotisationConfig;

    // 🔵 NOTIFICATIONS
    @OneToMany(mappedBy = "association", cascade = CascadeType.ALL, orphanRemoval = true)
    List<NotificationEntity> notifications = new ArrayList<>();

    // 🔵 EMAILS ENVOYES
    @OneToMany(mappedBy = "association", cascade = CascadeType.ALL, orphanRemoval = true)
    List<EmailEnvoyeEntity> emailsEnvoyes = new ArrayList<>();

    @OneToMany(mappedBy = "association", cascade = CascadeType.ALL, orphanRemoval = true)
    List<BureauEntity> bureaux = new ArrayList<>();

    @OneToMany(mappedBy = "association", cascade = CascadeType.ALL, orphanRemoval = true)
    List<ProjetEntity> projets = new ArrayList<>();

    @PrePersist
    public void prePersist() {
        this.dateCreation = LocalDateTime.now();
    }
}