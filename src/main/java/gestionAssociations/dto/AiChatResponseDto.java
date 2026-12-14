package gestionAssociations.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiChatResponseDto {

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private AiConversationDto conversation;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private AiMessageDto message;

    @Builder.Default
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private List<AiToolExecutionDto> toolExecutions = List.of();

    @Builder.Default
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private List<AiActionConfirmationDto> pendingConfirmations = List.of();

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long totalExecutionTimeMs;
}