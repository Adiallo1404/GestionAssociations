package gestionAssociations.entity;


import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "email_codes")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = "user")
public class EmailCodeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    Long id;

    @NotBlank
    @Email
    @Column(nullable = false)
    String email;

    @NotBlank
    @Column(nullable = false, length = 10)
    String code;

    @Column(name = "date_envoi", updatable = false)
    LocalDateTime dateEnvoi;

    @Column(name = "date_expiration")
    LocalDateTime dateExpiration;

    // 🔵 Optionnel
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", foreignKey = @ForeignKey(name = "fk_email_code_user"))
    UserEntity user;

    @PrePersist
    public void prePersist() {
        this.dateEnvoi = LocalDateTime.now();
        if (this.dateExpiration == null) {
            this.dateExpiration = this.dateEnvoi.plusMinutes(15); // expire après 15 minutes
        }
    }

}
