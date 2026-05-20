package gestionAssociations.entity;


import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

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
    Long id;

    @NotBlank(message = "Le prénom est obligatoire")
    @Column(name = "first_name", nullable = false)
    String firstName;


    @NotBlank(message = "Le nom est obligatoire")
    @Column(name = "last_name", nullable = false)
    String lastName;


    @NotBlank(message = "Le téléphone est obligatoire")
    @Column(length = 20, nullable = false)
    String phone;

    @NotBlank(message = "L'adresse est obligatoire")
    @Column(length = 255, nullable = false)
    String address;

    @Email(message = "Format email invalide")
    @Column(length = 150, nullable = false)
    String email;


    @Column(name = "postal_address", length = 255)
    String postalAddress;

    @Column(name = "membership_date")
    LocalDateTime membershipDate;


    @Column(nullable = false)
    @Builder.Default
    Boolean active = true;

    @Column(name = "created_at", updatable = false)
    LocalDateTime createdAt;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "association_id", nullable = false, foreignKey = @ForeignKey(name = "fk_member_association"))
    AssociationEntity association;

    @OneToMany(mappedBy = "member", cascade = CascadeType.ALL, orphanRemoval = true)
    List<BureauEntity> bureaux = new ArrayList<>();

    @OneToMany(mappedBy = "chefDeProjet", cascade = CascadeType.ALL, orphanRemoval = true)
    List<ProjetEntity> projets = new ArrayList<>();

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
        if (this.active == null) {
            this.active = true;
        }
    }
}