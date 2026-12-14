package gestionAssociations.entity;

import gestionAssociations.enums.AiActionStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@EntityListeners(AuditingEntityListener.class)
@Table(name = "ai_action_confirmations", indexes = {
        @Index(name = "idx_ai_action_status_expiration",
                columnList = "status, expires_at")
})
public class AiActionConfirmationEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tool_execution_id",
            nullable = false, unique = true)
    @ToString.Exclude
    private AiToolExecutionEntity toolExecution;

    @NotBlank
    @Column(name = "action_name", nullable = false, length = 150)
    private String actionName;

    @NotBlank
    @Column(nullable = false, columnDefinition = "TEXT")
    @ToString.Exclude
    private String description;

    @Column(nullable = false, columnDefinition = "TEXT")
    @ToString.Exclude
    private String payload;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private AiActionStatus status = AiActionStatus.PENDING;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "decided_by")
    @ToString.Exclude
    private UserEntity decidedBy;

    @Column(name = "decision_reason", columnDefinition = "TEXT")
    @ToString.Exclude
    private String decisionReason;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;

    @Column(name = "decided_at")
    private LocalDateTime decidedAt;

    @Version
    private Long version;
}