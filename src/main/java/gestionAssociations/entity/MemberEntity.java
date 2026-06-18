package gestionAssociations.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "members")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = {"association"})
public class MemberEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @Column(name = "first_name", nullable = false)
    private String firstName;

    @Column(name = "last_name", nullable = false)
    private String lastName;

    @Column(length = 20, nullable = false)
    private String phone;

    @Column(length = 255, nullable = false)
    private String address;

    @Column(length = 150, nullable = false, unique = true)
    private String email;

    @Column(name = "postal_address", length = 255)
    private String postalAddress;

    @Column(name = "membership_date")
    private LocalDateTime membershipDate;

    @Column(nullable = false)
    @Builder.Default
    private Boolean active = true;

    // Automatically set by Hibernate on insert; never updated
    @CreationTimestamp
    @Column(name = "created_at", updatable = false, nullable = false)
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "association_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_member_association"))
    private AssociationEntity association;

    @OneToMany(mappedBy = "member", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BureauEntity> bureaux = new ArrayList<>();

    @OneToMany(mappedBy = "chefDeProjet", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProjetEntity> projets = new ArrayList<>();
}