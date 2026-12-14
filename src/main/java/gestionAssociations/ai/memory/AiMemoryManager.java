package gestionAssociations.ai.memory;

import gestionAssociations.dto.AiMessageDto;
import gestionAssociations.enums.AiMessageRole;
import gestionAssociations.services.AiMessageService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AiMemoryManager {

    static final int MAX_SUPPORTED_MESSAGES = 100;
    static final int MESSAGE_OVERHEAD_TOKENS = 8;

    final AiMessageService aiMessageService;

    @Value("${ai.memory.max-messages:30}")
    int maxMessages;

    @Value("${ai.memory.max-context-tokens:12000}")
    int maxContextTokens;

    /**
     * Rebuilds the conversation context within the configured budget.
     */
    public List<Message> buildContext(
            Long associationId,
            Long conversationId,
            Long currentMessageId) {

        validateContext(
                associationId,
                conversationId,
                currentMessageId
        );

        validateConfiguration();

        AiMessageDto currentMessage =
                aiMessageService.getMessageById(
                        associationId,
                        conversationId,
                        currentMessageId
                );

        if (currentMessage.getRole() != AiMessageRole.USER) {

            throw new IllegalArgumentException(
                    "Current message must be a user message"
            );
        }

        List<AiMessageDto> recentMessages =
                aiMessageService.getRecentMessages(
                        associationId,
                        conversationId,
                        maxMessages
                );

        int currentMessageTokens =
                estimateTokens(currentMessage.getContent());

        if (currentMessageTokens > maxContextTokens) {

            throw new IllegalArgumentException(
                    "Current message exceeds the context token budget"
            );
        }

        List<Message> context = new ArrayList<>();

        context.add(toSpringAiMessage(currentMessage));

        int usedTokens = currentMessageTokens;

        for (int index = recentMessages.size() - 1;
             index >= 0;
             index--) {

            AiMessageDto message = recentMessages.get(index);

            if (!isBeforeCurrentMessage(
                    message, currentMessage)) {
                continue;
            }

            if (!isSupportedRole(message.getRole())) {
                continue;
            }

            if (message.getContent() == null
                    || message.getContent().isBlank()) {
                continue;
            }

            if (context.size() >= maxMessages) {
                break;
            }

            int messageTokens =
                    estimateTokens(message.getContent());

            if (messageTokens > maxContextTokens - usedTokens) {
                break;
            }

            context.add(toSpringAiMessage(message));

            usedTokens += messageTokens;
        }

        Collections.reverse(context);

        // Keep the conversation history starting with a user message.
        while (!context.isEmpty()
                && context.get(0) instanceof AssistantMessage) {

            Message removed = context.remove(0);

            usedTokens -= estimateTokens(removed.getText());
        }

        log.debug(
                "buildContext end ok - conversationId: {}, messages: {}, estimatedTokens: {}",
                conversationId,
                context.size(),
                usedTokens
        );

        return List.copyOf(context);
    }

    /**
     * Estimates the token consumption of a text message.
     */
    public int estimateTokens(String content) {

        if (content == null || content.isBlank()) {
            return 0;
        }

        return (int) Math.ceil(content.length() / 3.0)
                + MESSAGE_OVERHEAD_TOKENS;
    }

    private Message toSpringAiMessage(AiMessageDto message) {

        return switch (message.getRole()) {

            case USER ->
                    new UserMessage(message.getContent());

            case ASSISTANT ->
                    new AssistantMessage(message.getContent());

            default ->
                    throw new IllegalArgumentException(
                            "Unsupported conversation message role"
                    );
        };
    }

    private boolean isSupportedRole(AiMessageRole role) {

        return role == AiMessageRole.USER
                || role == AiMessageRole.ASSISTANT;
    }

    private boolean isBeforeCurrentMessage(
            AiMessageDto message,
            AiMessageDto currentMessage) {

        int dateComparison = message.getCreatedAt()
                .compareTo(currentMessage.getCreatedAt());

        return dateComparison < 0
                || (dateComparison == 0
                && message.getId() < currentMessage.getId());
    }

    private void validateContext(
            Long associationId,
            Long conversationId,
            Long currentMessageId) {

        if (associationId == null || associationId <= 0) {

            throw new IllegalArgumentException(
                    "Association ID must be positive"
            );
        }

        if (conversationId == null || conversationId <= 0) {

            throw new IllegalArgumentException(
                    "Conversation ID must be positive"
            );
        }

        if (currentMessageId == null || currentMessageId <= 0) {

            throw new IllegalArgumentException(
                    "Current message ID must be positive"
            );
        }
    }

    private void validateConfiguration() {

        if (maxMessages <= 0
                || maxMessages > MAX_SUPPORTED_MESSAGES) {

            throw new IllegalStateException(
                    "Maximum memory messages must be between 1 and 100"
            );
        }

        if (maxContextTokens <= MESSAGE_OVERHEAD_TOKENS) {

            throw new IllegalStateException(
                    "Invalid memory context token budget"
            );
        }
    }
}