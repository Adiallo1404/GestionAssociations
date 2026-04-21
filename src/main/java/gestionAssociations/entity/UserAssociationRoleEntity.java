package gestionAssociations.entity;


import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "user_association_roles", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"user_id", "association_id"}, name = "uk_user_association")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = {"user", "association", "role"})
public class UserAssociationRoleEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;  // ← private ajouté

    @Column(name = "assigned_at", updatable = false)
    private LocalDateTime assignedAt;  // ← private ajouté

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;  // ← private ajouté

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "association_id", nullable = false)
    private AssociationEntity association;  // ← private ajouté

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "role_id", nullable = false)
    private RoleEntity role;  // ← private ajouté

    @PrePersist
    public void prePersist() {
        this.assignedAt = LocalDateTime.now();
    }
}
