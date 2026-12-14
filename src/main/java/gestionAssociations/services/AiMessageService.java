package gestionAssociations.services;

import gestionAssociations.dto.AiMessageDto;
import gestionAssociations.enums.AiProvider;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface AiMessageService {

    /**
     * Saves a user message in the specified conversation.
     */
    AiMessageDto saveUserMessage(
            Long associationId,
            Long conversationId,
            String content
    );

    /**
     * Saves an assistant response with its model metadata.
     */
    AiMessageDto saveAssistantMessage(
            Long associationId,
            Long conversationId,
            String content,
            AiProvider provider,
            String model,
            Integer inputTokens,
            Integer outputTokens,
            Long responseTimeMs
    );

    /**
     * Retrieves a message from the specified conversation.
     */
    AiMessageDto getMessageById(
            Long associationId,
            Long conversationId,
            Long messageId
    );

    /**
     * Retrieves the paginated conversation history.
     */
    Page<AiMessageDto> getConversationMessages(
            Long associationId,
            Long conversationId,
            Pageable pageable
    );

    /**
     * Retrieves recent messages in chronological order.
     */
    List<AiMessageDto> getRecentMessages(
            Long associationId,
            Long conversationId,
            int limit
    );
}