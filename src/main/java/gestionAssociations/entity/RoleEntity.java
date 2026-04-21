package gestionAssociations.entity;

import gestionAssociations.enums.Permission;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = "userAssociationRoles")
@EntityListeners(AuditingEntityListener.class)
@Table(name = "roles")
public class RoleEntity {

    @Id
    @Column(name = "roleid", unique = true, nullable = false)
    @GeneratedValue(strategy = GenerationType.TABLE , generator = "RoleGen")
    @EqualsAndHashCode.Include
    Long id;

    @NotBlank(message = "Le nom du rôle est obligatoire")
    @Column(nullable = false, unique = true, length = 50)
    String name;

    @Column(length = 255)
    String description;

    @Column(name = "external_reference", length = 100)
    String externalReference;

    @CreatedDate
    @Column(name = "creation_date", updatable = false, nullable = false)
    LocalDateTime creationDate;

    @LastModifiedDate
    @Column(name = "modification_date")
    LocalDateTime modificationDate;

    @ElementCollection(targetClass = Permission.class)
    @CollectionTable(name = "role_permissions", joinColumns = @JoinColumn(name = "role_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "permission", nullable = false)
    @Builder.Default
    Collection<Permission> permissions = new ArrayList<>();

    @OneToMany(mappedBy = "role", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    @Builder.Default
    List<UserAssociationRoleEntity> userAssociationRoles = new ArrayList<>();
}