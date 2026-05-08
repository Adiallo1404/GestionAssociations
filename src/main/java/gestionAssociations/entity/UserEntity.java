package gestionAssociations.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = "userAssociationRoles")
@Table(name = "users")
public class UserEntity  {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    @EqualsAndHashCode.Include
    Long id;

    @NotBlank(message = "L'email est obligatoire")
    @Email(message = "Format email invalide")
    @Column(nullable = false, unique = true, length = 255)
    String email;

    @NotBlank(message = "Le prénom est obligatoire")
    @Size(max = 100)
    @Column(name = "first_name", nullable = false, length = 100)
    String firstName;

    @NotBlank(message = "Le nom est obligatoire")
    @Column(name = "last_name", nullable = false, length = 100)
    String lastName;

    @Column(nullable = false)
    @Builder.Default
    Boolean active = true;

    @CreatedDate
    @Column(name = "date_creation", updatable = false, nullable = false)
    LocalDateTime dateCreation;

    @LastModifiedDate
    @Column(name = "last_modified")
    LocalDateTime lastModified;

    @Column(name = "last_login_at")
    LocalDateTime lastLoginAt;

    @NotBlank
    @Column(nullable = false)
    String password;

    // 🔵 Liens vers les rôles dans les associations
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<UserAssociationRoleEntity> userAssociationRoles = new ArrayList<>();


    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", foreignKey = @ForeignKey(name = "fk_user_member"))
    private MemberEntity member;

    @Enumerated(EnumType.STRING)
    @Column(name = "global_role", length = 50, nullable = false)
    private GlobalRole globalRole;

    public enum GlobalRole {
        SUPER_ADMIN,
        ADMIN,
        USER
    }

    @PrePersist
    public void prePersist() {
        this.dateCreation = LocalDateTime.now();
        if (this.active == null) {
            this.active = true;
        }
    }
}