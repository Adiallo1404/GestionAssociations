package gestionAssociations.services.impl;

import gestionAssociations.dto.AiMessageDto;
import gestionAssociations.entity.AiConversationEntity;
import gestionAssociations.entity.AiMessageEntity;
import gestionAssociations.entity.UserEntity;
import gestionAssociations.enums.AiConversationStatus;
import gestionAssociations.enums.AiMessageRole;
import gestionAssociations.enums.AiProvider;
import gestionAssociations.exception.ResourceNotFoundException;
import gestionAssociations.mapper.AiMessageMapper;
import gestionAssociations.repository.AiConversationRepository;
import gestionAssociations.repository.AiMessageRepository;
import gestionAssociations.repository.AssociationRepository;
import gestionAssociations.security.SecurityUtils;
import gestionAssociations.services.AiMessageService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AiMessageServiceImpl implements AiMessageService {

    static final String CONVERSATION = "AI Conversation";
    static final String MESSAGE = "AI Message";

    static final int MAX_USER_MESSAGE_LENGTH = 10000;
    static final int MAX_MODEL_LENGTH = 100;
    static final int MAX_PAGE_SIZE = 100;
    static final int MAX_RECENT_MESSAGES = 100;

    static final Set<AiMessageRole> VISIBLE_ROLES = Set.of(
            AiMessageRole.USER,
            AiMessageRole.ASSISTANT
    );

    AiMessageRepository aiMessageRepository;
    AiConversationRepository aiConversationRepository;
    AssociationRepository associationRepository;
    AiMessageMapper aiMessageMapper;
    SecurityUtils securityUtils;

    @Override
    public AiMessageDto saveUserMessage(
            Long associationId,
            Long conversationId,
            String content) {

        validateContent(content);

        if (content.length() > MAX_USER_MESSAGE_LENGTH) {
            throw new IllegalArgumentException(
                    "Message must not exceed 10000 characters"
            );
        }

        AiConversationEntity conversation =
                findOwnedConversation(associationId, conversationId);

        checkConversationActive(conversation);

        AiMessageEntity message = new AiMessageEntity();

        message.setConversation(conversation);
        message.setRole(AiMessageRole.USER);
        message.setContent(content);

        return persistMessage(message, conversation);
    }

    @Override
    public AiMessageDto saveAssistantMessage(
            Long associationId,
            Long conversationId,
            String content,
            AiProvider provider,
            String model,
            Integer inputTokens,
            Integer outputTokens,
            Long responseTimeMs) {

        validateContent(content);

        validateModelMetadata(
                provider,
                model,
                inputTokens,
                outputTokens,
                responseTimeMs
        );

        AiConversationEntity conversation =
                findOwnedConversation(associationId, conversationId);

        checkConversationActive(conversation);

        AiMessageEntity message = new AiMessageEntity();

        message.setConversation(conversation);
        message.setRole(AiMessageRole.ASSISTANT);
        message.setContent(content);
        message.setProvider(provider);
        message.setModel(model);
        message.setInputTokens(inputTokens);
        message.setOutputTokens(outputTokens);
        message.setResponseTimeMs(responseTimeMs);

        return persistMessage(message, conversation);
    }

    @Override
    @Transactional(readOnly = true)
    public AiMessageDto getMessageById(
            Long associationId,
            Long conversationId,
            Long messageId) {

        AiConversationEntity conversation =
                findOwnedConversation(associationId, conversationId);

        AiMessageEntity message = aiMessageRepository
                .findByIdAndConversationIdAndConversationUserIdAndConversationAssociationId(
                        messageId,
                        conversationId,
                        conversation.getUser().getId(),
                        associationId
                )
                .filter(entity -> VISIBLE_ROLES.contains(entity.getRole()))
                .orElseThrow(() ->
                        new ResourceNotFoundException(MESSAGE, messageId));

        log.debug("getMessageById end ok - id: {}", messageId);

        return aiMessageMapper.toDto(message);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AiMessageDto> getConversationMessages(
            Long associationId,
            Long conversationId,
            Pageable pageable) {

        AiConversationEntity conversation =
                findOwnedConversation(associationId, conversationId);

        Page<AiMessageDto> result = aiMessageRepository
                .findByConversationIdAndConversationUserIdAndConversationAssociationIdAndRoleInOrderByCreatedAtAscIdAsc(
                        conversationId,
                        conversation.getUser().getId(),
                        associationId,
                        VISIBLE_ROLES,
                        normalizePageable(pageable)
                )
                .map(aiMessageMapper::toDto);

        log.debug(
                "getConversationMessages end ok - conversationId: {}, total: {}",
                conversationId,
                result.getTotalElements()
        );

        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AiMessageDto> getRecentMessages(
            Long associationId,
            Long conversationId,
            int limit) {

        if (limit <= 0 || limit > MAX_RECENT_MESSAGES) {
            throw new IllegalArgumentException(
                    "Message limit must be between 1 and 100"
            );
        }

        AiConversationEntity conversation =
                findOwnedConversation(associationId, conversationId);

        List<AiMessageEntity> messages = new ArrayList<>(
                aiMessageRepository
                        .findByConversationIdAndConversationUserIdAndConversationAssociationIdAndRoleInOrderByCreatedAtDescIdDesc(
                                conversationId,
                                conversation.getUser().getId(),
                                associationId,
                                VISIBLE_ROLES,
                                PageRequest.of(0, limit)
                        )
        );

        // Restore chronological order for conversational memory.
        Collections.reverse(messages);

        log.debug(
                "getRecentMessages end ok - conversationId: {}, count: {}",
                conversationId,
                messages.size()
        );

        return messages.stream()
                .map(aiMessageMapper::toDto)
                .toList();
    }

    // Private helpers

    private AiMessageDto persistMessage(
            AiMessageEntity message,
            AiConversationEntity conversation) {

        conversation.setUpdatedAt(LocalDateTime.now());

        AiMessageEntity saved =
                aiMessageRepository.saveAndFlush(message);

        log.info(
                "persistMessage end ok - id: {}, conversationId: {}, role: {}",
                saved.getId(),
                conversation.getId(),
                saved.getRole()
        );

        return aiMessageMapper.toDto(saved);
    }

    private AiConversationEntity findOwnedConversation(
            Long associationId,
            Long conversationId) {

        UserEntity currentUser = securityUtils.getCurrentUser();

        if (!securityUtils.isSuperAdmin()
                && !associationRepository
                .existsByIdAndUserAssociationRolesUserId(
                        associationId,
                        currentUser.getId()
                )) {

            throw new AccessDeniedException(
                    "Access denied: you do not belong to this association"
            );
        }

        return aiConversationRepository
                .findByIdAndUserIdAndAssociationId(
                        conversationId,
                        currentUser.getId(),
                        associationId
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                CONVERSATION,
                                conversationId
                        ));
    }

    private void checkConversationActive(
            AiConversationEntity conversation) {

        if (conversation.getStatus() != AiConversationStatus.ACTIVE) {

            throw new IllegalStateException(
                    "Cannot send messages to an archived conversation"
            );
        }
    }

    private void validateContent(String content) {

        if (content == null || content.isBlank()) {

            throw new IllegalArgumentException(
                    "Message content is required"
            );
        }
    }

    private void validateModelMetadata(
            AiProvider provider,
            String model,
            Integer inputTokens,
            Integer outputTokens,
            Long responseTimeMs) {

        if (provider == null) {

            throw new IllegalArgumentException(
                    "AI provider is required"
            );
        }

        if (model == null || model.isBlank()) {

            throw new IllegalArgumentException(
                    "AI model is required"
            );
        }

        if (model.length() > MAX_MODEL_LENGTH) {

            throw new IllegalArgumentException(
                    "AI model must not exceed 100 characters"
            );
        }

        if (inputTokens != null && inputTokens < 0) {

            throw new IllegalArgumentException(
                    "Input tokens must not be negative"
            );
        }

        if (outputTokens != null && outputTokens < 0) {

            throw new IllegalArgumentException(
                    "Output tokens must not be negative"
            );
        }

        if (responseTimeMs == null || responseTimeMs < 0) {

            throw new IllegalArgumentException(
                    "Response time must be non-negative"
            );
        }
    }

    private Pageable normalizePageable(Pageable pageable) {

        if (pageable == null || pageable.isUnpaged()) {

            return PageRequest.of(0, 20);
        }

        return PageRequest.of(
                pageable.getPageNumber(),
                Math.min(pageable.getPageSize(), MAX_PAGE_SIZE)
        );
    }
}