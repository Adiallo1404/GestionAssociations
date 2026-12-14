package gestionAssociations.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import gestionAssociations.enums.AiMessageRole;
import gestionAssociations.enums.AiProvider;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiMessageDto {

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long id;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long conversationId;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private AiMessageRole role;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String content;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private AiProvider provider;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String model;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Integer inputTokens;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Integer outputTokens;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long responseTimeMs;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private LocalDateTime createdAt;
}