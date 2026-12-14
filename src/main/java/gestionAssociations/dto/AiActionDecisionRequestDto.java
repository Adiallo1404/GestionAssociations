package gestionAssociations.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiActionDecisionRequestDto {

    @NotNull(message = "Approval decision is required")
    private Boolean approved;

    @Size(max = 1000, message = "Decision reason must not exceed 1000 characters")
    private String decisionReason;
}