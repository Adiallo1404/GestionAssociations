package gestionAssociations.services.impl;

import gestionAssociations.ai.tool.AiToolRegistry;
import gestionAssociations.dto.AiToolExecutionDto;
import gestionAssociations.entity.AiActionConfirmationEntity;
import gestionAssociations.entity.AiConversationEntity;
import gestionAssociations.entity.AiMessageEntity;
import gestionAssociations.entity.AiToolExecutionEntity;
import gestionAssociations.enums.AiActionStatus;
import gestionAssociations.enums.AiConversationStatus;
import gestionAssociations.enums.AiMessageRole;
import gestionAssociations.enums.AiToolExecutionStatus;
import gestionAssociations.enums.Permission;
import gestionAssociations.exception.ResourceNotFoundException;
import gestionAssociations.mapper.AiToolExecutionMapper;
import gestionAssociations.repository.AiActionConfirmationRepository;
import gestionAssociations.repository.AiConversationRepository;
import gestionAssociations.repository.AiMessageRepository;
import gestionAssociations.repository.AiToolExecutionRepository;
import gestionAssociations.security.SecurityUtils;
import gestionAssociations.services.AiToolExecutionService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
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

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AiToolExecutionServiceImpl implements AiToolExecutionService {

    static final String CONVERSATION = "AI Conversation";
    static final String MESSAGE = "AI Message";
    static final String TOOL_EXECUTION = "AI Tool Execution";

    static final int MAX_TOOL_NAME_LENGTH = 64;
    static final int MAX_TOOL_CALL_ID_LENGTH = 255;
    static final int MAX_ARGUMENTS_LENGTH = 100000;
    static final int MAX_RESULT_LENGTH = 100000;
    static final int MAX_PAGE_SIZE = 100;

    AiToolExecutionRepository aiToolExecutionRepository;
    AiActionConfirmationRepository aiActionConfirmationRepository;
    AiConversationRepository aiConversationRepository;
    AiMessageRepository aiMessageRepository;
    AiToolExecutionMapper aiToolExecutionMapper;
    AiToolRegistry aiToolRegistry;
    SecurityUtils securityUtils;
    EntityManager entityManager;

    @Override
    public AiToolExecutionDto createToolExecution(
            Long associationId,
            Long conversationId,
            Long messageId,
            String toolName,
            String toolCallId,
            String arguments) {

        validateToolExecution(
                toolName,
                toolCallId,
                arguments
        );

        checkToolAuthorization(
                associationId,
                toolName
        );

        AiConversationEntity conversation =
                findOwnedConversation(
                        associationId,
                        conversationId
                );

        checkConversationActive(conversation);

        AiMessageEntity message =
                findOwnedMessage(conversation, messageId);

        if (message.getRole() != AiMessageRole.USER) {

            throw new IllegalArgumentException(
                    "Tool execution must reference a user message"
            );
        }

        if (toolCallId != null) {

            var existing = aiToolExecutionRepository
                    .findByMessageIdAndToolCallId(
                            messageId,
                            toolCallId
                    );

            if (existing.isPresent()) {

                AiToolExecutionEntity execution = existing.get();

                if (!Objects.equals(
                        execution.getToolName(), toolName)
                        || !Objects.equals(
                        execution.getArguments(), arguments)) {

                    throw new IllegalStateException(
                            "Tool call ID already exists with different data"
                    );
                }

                return toSafeDto(execution);
            }
        }

        AiToolExecutionEntity execution =
                new AiToolExecutionEntity();

        execution.setMessage(message);
        execution.setToolName(toolName);
        execution.setToolCallId(toolCallId);
        execution.setArguments(arguments);
        execution.setStatus(AiToolExecutionStatus.PENDING);

        AiToolExecutionEntity saved =
                aiToolExecutionRepository.saveAndFlush(execution);

        log.info(
                "createToolExecution end ok - id: {}, tool: {}, messageId: {}",
                saved.getId(),
                toolName,
                messageId
        );

        return toSafeDto(saved);
    }

    @Override
    public AiToolExecutionDto startExecution(
            Long associationId,
            Long executionId) {

        AiToolExecutionEntity execution =
                findOwnedExecutionForUpdate(
                        associationId,
                        executionId
                );

        checkConversationActive(
                execution.getMessage().getConversation()
        );

        checkStatus(
                execution,
                AiToolExecutionStatus.PENDING
        );

        AiToolRegistry.RegisteredTool registeredTool =
                checkToolAuthorization(
                        associationId,
                        execution.getToolName()
                );

        LocalDateTime now = LocalDateTime.now();

        checkActionConfirmation(
                execution,
                registeredTool,
                now
        );

        execution.setStatus(AiToolExecutionStatus.RUNNING);
        execution.setStartedAt(now);

        return persistExecution(execution);
    }

    @Override
    public AiToolExecutionDto completeExecution(
            Long associationId,
            Long executionId,
            String result) {

        validateRequiredText(
                result,
                MAX_RESULT_LENGTH,
                "Tool result"
        );

        AiToolExecutionEntity execution =
                findOwnedExecutionForUpdate(
                        associationId,
                        executionId
                );

        checkStatus(
                execution,
                AiToolExecutionStatus.RUNNING
        );

        execution.setResult(result);

        finishExecution(
                execution,
                AiToolExecutionStatus.SUCCESS
        );

        return persistExecution(execution);
    }

    @Override
    public AiToolExecutionDto failExecution(
            Long associationId,
            Long executionId,
            String errorMessage) {

        if (errorMessage == null || errorMessage.isBlank()) {

            throw new IllegalArgumentException(
                    "Tool error message is required"
            );
        }

        AiToolExecutionEntity execution =
                findOwnedExecutionForUpdate(
                        associationId,
                        executionId
                );

        checkStatus(
                execution,
                AiToolExecutionStatus.RUNNING
        );

        // Do not persist raw technical errors.
        execution.setErrorMessage(
                "Tool execution failed"
        );

        finishExecution(
                execution,
                AiToolExecutionStatus.FAILED
        );

        return persistExecution(execution);
    }

    @Override
    public AiToolExecutionDto rejectExecution(
            Long associationId,
            Long executionId) {

        AiToolExecutionEntity execution =
                findOwnedExecutionForUpdate(
                        associationId,
                        executionId
                );

        checkStatus(
                execution,
                AiToolExecutionStatus.PENDING
        );

        updateConfirmationOnTermination(
                execution,
                AiActionStatus.REJECTED
        );

        finishExecution(
                execution,
                AiToolExecutionStatus.REJECTED
        );

        return persistExecution(execution);
    }

    @Override
    public AiToolExecutionDto cancelExecution(
            Long associationId,
            Long executionId) {

        AiToolExecutionEntity execution =
                findOwnedExecutionForUpdate(
                        associationId,
                        executionId
                );

        checkStatus(
                execution,
                AiToolExecutionStatus.PENDING
        );

        updateConfirmationOnTermination(
                execution,
                AiActionStatus.CANCELLED
        );

        finishExecution(
                execution,
                AiToolExecutionStatus.CANCELLED
        );

        return persistExecution(execution);
    }

    @Override
    @Transactional(readOnly = true)
    public AiToolExecutionDto getToolExecutionById(
            Long associationId,
            Long executionId) {

        securityUtils.checkAssociationAccess(associationId);

        Long userId = securityUtils.getCurrentUserId();

        AiToolExecutionEntity execution =
                aiToolExecutionRepository.findById(executionId)
                        .filter(entity ->
                                Objects.equals(
                                        entity.getMessage()
                                                .getConversation()
                                                .getUser()
                                                .getId(),
                                        userId))
                        .filter(entity ->
                                Objects.equals(
                                        entity.getMessage()
                                                .getConversation()
                                                .getAssociation()
                                                .getId(),
                                        associationId))
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        TOOL_EXECUTION,
                                        executionId));

        return toSafeDto(execution);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AiToolExecutionDto> getMessageToolExecutions(
            Long associationId,
            Long conversationId,
            Long messageId) {

        AiConversationEntity conversation =
                findOwnedConversation(
                        associationId,
                        conversationId
                );

        findOwnedMessage(conversation, messageId);

        return aiToolExecutionRepository
                .findByMessageIdOrderByCreatedAtAscIdAsc(messageId)
                .stream()
                .map(this::toSafeDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AiToolExecutionDto> getConversationToolExecutions(
            Long associationId,
            Long conversationId,
            Pageable pageable) {

        findOwnedConversation(
                associationId,
                conversationId
        );

        return aiToolExecutionRepository
                .findByMessageConversationIdOrderByCreatedAtDescIdDesc(
                        conversationId,
                        normalizePageable(pageable))
                .map(this::toSafeDto);
    }

    /**
     * Enforces the current authorization policy of a tool.
     */
    private AiToolRegistry.RegisteredTool checkToolAuthorization(
            Long associationId,
            String toolName) {

        securityUtils.checkPermission(
                associationId,
                Permission.AI_CHAT
        );

        AiToolRegistry.RegisteredTool registeredTool =
                aiToolRegistry.getTool(toolName);

        aiToolRegistry.checkAuthorization(
                toolName,
                associationId
        );

        if (registeredTool.confirmationRequired()
                && registeredTool.scope()
                == AiToolRegistry.ToolScope.ASSOCIATION_ADMIN) {

            securityUtils.checkPermission(
                    associationId,
                    Permission.AI_ADMINISTRATIVE_ACTION_APPROVE
            );
        }

        return registeredTool;
    }

    /**
     * Enforces mandatory confirmation and validates the approved payload.
     */
    private void checkActionConfirmation(
            AiToolExecutionEntity execution,
            AiToolRegistry.RegisteredTool registeredTool,
            LocalDateTime now) {

        var existing = aiActionConfirmationRepository
                .findByToolExecutionId(execution.getId());

        if (existing.isEmpty()) {

            if (registeredTool.confirmationRequired()) {

                throw new AccessDeniedException(
                        "Tool execution requires human confirmation"
                );
            }

            return;
        }

        AiActionConfirmationEntity confirmation =
                existing.get();

        entityManager.refresh(
                confirmation,
                LockModeType.PESSIMISTIC_WRITE
        );

        if (!registeredTool.confirmationRequired()) {

            throw new IllegalStateException(
                    "Tool confirmation policy has changed"
            );
        }

        if (confirmation.getStatus()
                != AiActionStatus.APPROVED) {

            throw new AccessDeniedException(
                    "Tool execution requires approval"
            );
        }

        if (confirmation.getExpiresAt() == null
                || !confirmation.getExpiresAt().isAfter(now)) {

            throw new IllegalStateException(
                    "Action confirmation has expired"
            );
        }

        if (confirmation.getDecidedBy() == null
                || !Objects.equals(
                confirmation.getDecidedBy().getId(),
                securityUtils.getCurrentUserId())) {

            throw new AccessDeniedException(
                    "Action was not approved by the current user"
            );
        }

        if (confirmation.getDecidedAt() == null) {

            throw new IllegalStateException(
                    "Action approval date is missing"
            );
        }

        if (!Objects.equals(
                confirmation.getActionName(),
                execution.getToolName())
                || !Objects.equals(
                confirmation.getActionName(),
                registeredTool.name())) {

            throw new IllegalStateException(
                    "Approved action does not match the tool"
            );
        }

        if (!Objects.equals(
                confirmation.getPayload(),
                execution.getArguments())) {

            throw new IllegalStateException(
                    "Approved payload does not match tool arguments"
            );
        }

        if (!Objects.equals(
                confirmation.getDescription(),
                registeredTool.description())) {

            throw new IllegalStateException(
                    "Tool description has changed"
            );
        }
    }

    /**
     * Keeps pending confirmations consistent with terminated executions.
     */
    private void updateConfirmationOnTermination(
            AiToolExecutionEntity execution,
            AiActionStatus targetStatus) {

        aiActionConfirmationRepository
                .findByToolExecutionId(execution.getId())
                .ifPresent(confirmation -> {

                    entityManager.refresh(
                            confirmation,
                            LockModeType.PESSIMISTIC_WRITE
                    );

                    if (confirmation.getStatus()
                            == AiActionStatus.APPROVED) {

                        if (targetStatus != AiActionStatus.CANCELLED) {

                            throw new IllegalStateException(
                                    "An approved action can only be cancelled"
                            );
                        }

                        // Preserve the original approval for audit purposes.
                        return;
                    }

                    if (confirmation.getStatus()
                            != AiActionStatus.PENDING) {

                        throw new IllegalStateException(
                                "Confirmation is no longer pending"
                        );
                    }

                    LocalDateTime now = LocalDateTime.now();

                    if (!confirmation.getExpiresAt().isAfter(now)) {

                        confirmation.setStatus(AiActionStatus.EXPIRED);
                        confirmation.setDecidedAt(now);
                        confirmation.setDecisionReason(
                                "Confirmation expired"
                        );

                        if (targetStatus != AiActionStatus.CANCELLED) {

                            throw new IllegalStateException(
                                    "Expired actions must be cancelled"
                            );
                        }

                        return;
                    }

                    confirmation.setStatus(targetStatus);
                    confirmation.setDecidedBy(
                            securityUtils.getCurrentUser()
                    );
                    confirmation.setDecidedAt(now);
                });
    }

    private AiToolExecutionDto persistExecution(
            AiToolExecutionEntity execution) {

        AiToolExecutionEntity saved =
                aiToolExecutionRepository.saveAndFlush(execution);

        log.info(
                "persistExecution end ok - id: {}, tool: {}, status: {}",
                saved.getId(),
                saved.getToolName(),
                saved.getStatus()
        );

        return toSafeDto(saved);
    }

    private void finishExecution(
            AiToolExecutionEntity execution,
            AiToolExecutionStatus status) {

        LocalDateTime completedAt = LocalDateTime.now();

        execution.setStatus(status);
        execution.setCompletedAt(completedAt);

        if (execution.getStartedAt() != null) {

            long executionTimeMs = Duration.between(
                    execution.getStartedAt(),
                    completedAt
            ).toMillis();

            execution.setExecutionTimeMs(
                    Math.max(0, executionTimeMs)
            );
        }
    }

    private AiConversationEntity findOwnedConversation(
            Long associationId,
            Long conversationId) {

        securityUtils.checkAssociationAccess(associationId);

        Long userId = securityUtils.getCurrentUserId();

        return aiConversationRepository
                .findByIdAndUserIdAndAssociationId(
                        conversationId,
                        userId,
                        associationId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                CONVERSATION,
                                conversationId));
    }

    private AiMessageEntity findOwnedMessage(
            AiConversationEntity conversation,
            Long messageId) {

        return aiMessageRepository
                .findByIdAndConversationIdAndConversationUserIdAndConversationAssociationId(
                        messageId,
                        conversation.getId(),
                        conversation.getUser().getId(),
                        conversation.getAssociation().getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                MESSAGE,
                                messageId));
    }

    private AiToolExecutionEntity findOwnedExecutionForUpdate(
            Long associationId,
            Long executionId) {

        securityUtils.checkAssociationAccess(associationId);

        Long userId = securityUtils.getCurrentUserId();

        AiToolExecutionEntity execution =
                aiToolExecutionRepository
                        .findByIdAndMessageConversationUserIdAndMessageConversationAssociationId(
                                executionId,
                                userId,
                                associationId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        TOOL_EXECUTION,
                                        executionId));

        entityManager.refresh(
                execution,
                LockModeType.PESSIMISTIC_WRITE
        );

        return execution;
    }

    private void checkConversationActive(
            AiConversationEntity conversation) {

        if (conversation.getStatus()
                != AiConversationStatus.ACTIVE) {

            throw new IllegalStateException(
                    "Cannot execute tools in an archived conversation"
            );
        }
    }

    private void checkStatus(
            AiToolExecutionEntity execution,
            AiToolExecutionStatus expectedStatus) {

        if (execution.getStatus() != expectedStatus) {

            throw new IllegalStateException(
                    "Invalid tool execution status: expected "
                            + expectedStatus
                            + " but was "
                            + execution.getStatus()
            );
        }
    }

    private void validateToolExecution(
            String toolName,
            String toolCallId,
            String arguments) {

        validateRequiredText(
                toolName,
                MAX_TOOL_NAME_LENGTH,
                "Tool name"
        );

        if (toolCallId != null && toolCallId.isBlank()) {

            throw new IllegalArgumentException(
                    "Tool call ID must not be blank"
            );
        }

        validateLength(
                toolCallId,
                MAX_TOOL_CALL_ID_LENGTH,
                "Tool call ID"
        );

        validateRequiredText(
                arguments,
                MAX_ARGUMENTS_LENGTH,
                "Tool arguments"
        );
    }

    private void validateRequiredText(
            String value,
            int maxLength,
            String fieldName) {

        if (value == null || value.isBlank()) {

            throw new IllegalArgumentException(
                    fieldName + " is required"
            );
        }

        validateLength(
                value,
                maxLength,
                fieldName
        );
    }

    private void validateLength(
            String value,
            int maxLength,
            String fieldName) {

        if (value != null && value.length() > maxLength) {

            throw new IllegalArgumentException(
                    fieldName + " must not exceed "
                            + maxLength + " characters"
            );
        }
    }

    private AiToolExecutionDto toSafeDto(
            AiToolExecutionEntity execution) {

        AiToolExecutionDto dto =
                aiToolExecutionMapper.toDto(execution);

        if (execution.getStatus()
                == AiToolExecutionStatus.FAILED) {

            dto.setErrorMessage(
                    "Tool execution failed"
            );
        }

        return dto;
    }

    private Pageable normalizePageable(Pageable pageable) {

        if (pageable == null || pageable.isUnpaged()) {

            return PageRequest.of(0, 20);
        }

        return PageRequest.of(
                pageable.getPageNumber(),
                Math.min(
                        pageable.getPageSize(),
                        MAX_PAGE_SIZE)
        );
    }
}