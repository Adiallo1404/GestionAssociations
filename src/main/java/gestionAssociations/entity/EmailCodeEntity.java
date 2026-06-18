package gestionAssociations.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import java.time.LocalDateTime;

@Entity
@Table(name = "email_codes")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = "user")
@EntityListeners(AuditingEntityListener.class)
public class EmailCodeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @NotBlank
    @Email
    @Column(nullable = false)
    private String email;

    @NotBlank
    @Column(nullable = false, length = 10)
    private String code;

    @CreatedDate
    @Column(name = "date_envoi", updatable = false)
    private LocalDateTime dateEnvoi;

    @Column(name = "date_expiration")
    private LocalDateTime dateExpiration;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", foreignKey = @ForeignKey(name = "fk_email_code_user"))
    private UserEntity user;

    // Automatically sets the expiration date to 15 minutes after creation if not provided
    @PrePersist
    public void prePersist() {
        if (this.dateExpiration == null) {
            this.dateExpiration = LocalDateTime.now().plusMinutes(15);
        }
    }
}