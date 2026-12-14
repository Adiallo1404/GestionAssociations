package gestionAssociations.entity;

import gestionAssociations.enums.AiReminderDeliveryStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(
        name = "ai_reminder_deliveries",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_ai_reminder_execution_member",
                        columnNames = {
                                "tool_execution_id",
                                "member_id"
                        }
                ),
                @UniqueConstraint(
                        name = "uk_ai_reminder_idempotency_key",
                        columnNames = "idempotency_key"
                )
        },
        indexes = {
                @Index(
                        name = "idx_ai_reminder_association",
                        columnList = "association_id"
                ),
                @Index(
                        name = "idx_ai_reminder_status",
                        columnList = "status"
                )
        }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiReminderDeliveryEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "tool_execution_id",
            nullable = false,
            updatable = false,
            foreignKey = @ForeignKey(
                    name = "fk_ai_reminder_execution"
            )
    )
    private AiToolExecutionEntity toolExecution;

    @Column(
            name = "association_id",
            nullable = false,
            updatable = false
    )
    private Long associationId;

    @Column(
            name = "member_id",
            nullable = false,
            updatable = false
    )
    private Long memberId;

    @Column(
            name = "idempotency_key",
            nullable = false,
            updatable = false
    )
    private UUID idempotencyKey;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AiReminderDeliveryStatus status;

    @Column(name = "email_id")
    private Long emailId;

    @Column(name = "provider_message_id", length = 255)
    private String providerMessageId;

    @Column(name = "provider_http_status")
    private Integer providerHttpStatus;

    @Column(name = "error_code", length = 255)
    private String errorCode;

    @Column(
            name = "created_at",
            nullable = false,
            updatable = false
    )
    private LocalDateTime createdAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Version
    private Long version;

    @PrePersist
    protected void onCreate() {

        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }

        if (status == null) {
            status = AiReminderDeliveryStatus.PROCESSING;
        }
    }
}