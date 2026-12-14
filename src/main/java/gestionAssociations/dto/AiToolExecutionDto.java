package gestionAssociations.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import gestionAssociations.enums.AiToolExecutionStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiToolExecutionDto {

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long id;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long messageId;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String toolName;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private AiToolExecutionStatus status;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String errorMessage;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long executionTimeMs;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private LocalDateTime createdAt;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private LocalDateTime startedAt;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private LocalDateTime completedAt;
}