package gestionAssociations.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import gestionAssociations.enums.AiActionStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiActionConfirmationDto {

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long id;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long toolExecutionId;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String actionName;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String description;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String payload;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private AiActionStatus status;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long decidedById;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String decisionReason;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private LocalDateTime createdAt;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private LocalDateTime expiresAt;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private LocalDateTime decidedAt;
}