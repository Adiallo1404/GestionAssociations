package gestionAssociations.services.impl;

import gestionAssociations.ai.orchestrator.AiAgentOrchestrator;
import gestionAssociations.dto.AiActionDecisionRequestDto;
import gestionAssociations.dto.AiChatRequestDto;
import gestionAssociations.dto.AiChatResponseDto;
import gestionAssociations.dto.AiConversationDto;
import gestionAssociations.dto.AiMessageDto;
import gestionAssociations.enums.AiConversationStatus;
import gestionAssociations.enums.Permission;
import gestionAssociations.security.SecurityUtils;
import gestionAssociations.services.AiChatService;
import gestionAssociations.services.AiConversationService;
import gestionAssociations.services.AiMessageService;
import lombok.AccessLevel;

import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.function.Consumer;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AiChatServiceImpl implements AiChatService {

    static final int MAX_MESSAGE_LENGTH = 10000;
    static final int MAX_TITLE_LENGTH = 255;

    AiConversationService aiConversationService;
    AiMessageService aiMessageService;
    AiAgentOrchestrator aiAgentOrchestrator;
    SecurityUtils securityUtils;

    @Override
    public AiChatResponseDto chat(
            Long associationId,
            AiChatRequestDto request) {

        return processChat(
                associationId,
                request,
                null
        );
    }

    @Override
    public AiChatResponseDto streamChat(
            Long associationId,
            AiChatRequestDto request,
            Consumer<String> onChunk) {

        Objects.requireNonNull(
                onChunk,
                "Streaming callback is required"
        );

        return processChat(
                associationId,
                request,
                onChunk
        );
    }

    /**
     * Processes standard and streaming chat requests.
     */
    private AiChatResponseDto processChat(
            Long associationId,
            AiChatRequestDto request,
            Consumer<String> onChunk) {

        validateAssociationId(associationId);
        validateChatRequest(request);

        securityUtils.checkAssociationAccess(associationId);
        securityUtils.checkPermission(
                associationId,
                Permission.AI_CHAT
        );

        long startedAt = System.nanoTime();

        AiConversationDto conversation =
                resolveConversation(associationId, request);

        checkConversationActive(conversation);

        AiMessageDto userMessage =
                aiMessageService.saveUserMessage(
                        associationId,
                        conversation.getId(),
                        request.getMessage()
                );

        log.info(
                "Chat started - associationId: {}, conversationId: {}, messageId: {}, streaming: {}",
                associationId,
                conversation.getId(),
                userMessage.getId(),
                onChunk != null
        );

        AiChatResponseDto response;

        if (onChunk == null) {

            response = aiAgentOrchestrator.execute(
                    associationId,
                    conversation.getId(),
                    userMessage.getId()
            );

        } else {

            response = aiAgentOrchestrator.executeStreaming(
                    associationId,
                    conversation.getId(),
                    userMessage.getId(),
                    onChunk
            );
        }

        response.setTotalExecutionTimeMs(
                elapsedTimeMs(startedAt)
        );

        log.info(
                "Chat completed - conversationId: {}, durationMs: {}",
                conversation.getId(),
                response.getTotalExecutionTimeMs()
        );

        return response;
    }

    @Override
    public AiChatResponseDto processActionDecision(
            Long associationId,
            Long confirmationId,
            AiActionDecisionRequestDto request) {

        validateAssociationId(associationId);
        validateActionDecision(confirmationId, request);

        securityUtils.checkAssociationAccess(associationId);
        securityUtils.checkPermission(
                associationId,
                Permission.AI_CHAT
        );

        long startedAt = System.nanoTime();

        log.info(
                "Action decision started - associationId: {}, confirmationId: {}",
                associationId,
                confirmationId
        );

        AiChatResponseDto response =
                aiAgentOrchestrator.resume(
                        associationId,
                        confirmationId,
                        request
                );

        response.setTotalExecutionTimeMs(
                elapsedTimeMs(startedAt)
        );

        log.info(
                "Action decision completed - confirmationId: {}, durationMs: {}",
                confirmationId,
                response.getTotalExecutionTimeMs()
        );

        return response;
    }

    // Private helpers

    private AiConversationDto resolveConversation(
            Long associationId,
            AiChatRequestDto request) {

        if (request.getConversationId() != null) {

            return aiConversationService.getConversationById(
                    associationId,
                    request.getConversationId()
            );
        }

        return aiConversationService.createConversation(
                associationId,
                generateConversationTitle(request.getMessage())
        );
    }

    private String generateConversationTitle(String message) {

        String title = message.strip()
                .replaceAll("\\s+", " ");

        if (title.length() <= MAX_TITLE_LENGTH) {
            return title;
        }

        return title.substring(0, MAX_TITLE_LENGTH - 3)
                .stripTrailing() + "...";
    }

    private void checkConversationActive(
            AiConversationDto conversation) {

        if (conversation.getStatus()
                != AiConversationStatus.ACTIVE) {

            throw new IllegalStateException(
                    "Cannot send messages to an archived conversation"
            );
        }
    }

    private void validateAssociationId(Long associationId) {

        if (associationId == null || associationId <= 0) {

            throw new IllegalArgumentException(
                    "Association ID must be positive"
            );
        }
    }

    private void validateChatRequest(AiChatRequestDto request) {

        if (request == null) {

            throw new IllegalArgumentException(
                    "Chat request is required"
            );
        }

        if (request.getConversationId() != null
                && request.getConversationId() <= 0) {

            throw new IllegalArgumentException(
                    "Conversation ID must be positive"
            );
        }

        if (request.getMessage() == null
                || request.getMessage().isBlank()) {

            throw new IllegalArgumentException(
                    "Message is required"
            );
        }

        if (request.getMessage().length() > MAX_MESSAGE_LENGTH) {

            throw new IllegalArgumentException(
                    "Message must not exceed 10000 characters"
            );
        }
    }

    private void validateActionDecision(
            Long confirmationId,
            AiActionDecisionRequestDto request) {

        if (confirmationId == null || confirmationId <= 0) {

            throw new IllegalArgumentException(
                    "Confirmation ID must be positive"
            );
        }

        if (request == null || request.getApproved() == null) {

            throw new IllegalArgumentException(
                    "Approval decision is required"
            );
        }

        if (request.getDecisionReason() != null
                && request.getDecisionReason().length() > 1000) {

            throw new IllegalArgumentException(
                    "Decision reason must not exceed 1000 characters"
            );
        }
    }

    private long elapsedTimeMs(long startedAt) {

        return (System.nanoTime() - startedAt) / 1_000_000;
    }
}