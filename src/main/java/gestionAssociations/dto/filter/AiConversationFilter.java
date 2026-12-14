package gestionAssociations.dto.filter;

import gestionAssociations.enums.AiConversationStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AiConversationFilter {

    private String title;

    private AiConversationStatus status;

    private LocalDateTime createdAtFrom;

    private LocalDateTime createdAtTo;
}