package gestionAssociations.entity;

import gestionAssociations.enums.AiToolExecutionStatus;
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
@Table(name = "ai_tool_executions", indexes = {
        @Index(name = "idx_ai_tool_execution_message",
                columnList = "message_id"),
        @Index(name = "idx_ai_tool_execution_status",
                columnList = "status"),
        @Index(name = "idx_ai_tool_execution_created_at",
                columnList = "created_at")
})
public class AiToolExecutionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "message_id", nullable = false)
    @ToString.Exclude
    private AiMessageEntity message;

    @NotBlank
    @Column(name = "tool_name", nullable = false, length = 150)
    private String toolName;

    @Column(name = "tool_call_id", length = 255)
    private String toolCallId;

    @Column(columnDefinition = "TEXT")
    @ToString.Exclude
    private String arguments;

    @Column(columnDefinition = "TEXT")
    @ToString.Exclude
    private String result;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private AiToolExecutionStatus status =
            AiToolExecutionStatus.PENDING;

    @Column(name = "error_message", columnDefinition = "TEXT")
    @ToString.Exclude
    private String errorMessage;

    @Column(name = "execution_time_ms")
    private Long executionTimeMs;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "started_at")
    private LocalDateTime startedAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;
}