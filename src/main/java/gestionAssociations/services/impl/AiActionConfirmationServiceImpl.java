package gestionAssociations.services.impl;

import gestionAssociations.ai.tool.AiToolRegistry;
import gestionAssociations.dto.AiActionConfirmationDto;
import gestionAssociations.dto.AiActionDecisionRequestDto;
import gestionAssociations.entity.AiActionConfirmationEntity;
import gestionAssociations.entity.AiToolExecutionEntity;
import gestionAssociations.entity.UserEntity;
import gestionAssociations.enums.AiActionStatus;
import gestionAssociations.enums.AiConversationStatus;
import gestionAssociations.enums.AiToolExecutionStatus;
import gestionAssociations.enums.Permission;
import gestionAssociations.exception.ResourceNotFoundException;
import gestionAssociations.exception.AiActionConflictException;
import gestionAssociations.mapper.AiActionConfirmationMapper;
import gestionAssociations.repository.AiActionConfirmationRepository;
import gestionAssociations.repository.AiToolExecutionRepository;
import gestionAssociations.security.SecurityUtils;
import gestionAssociations.services.AiActionConfirmationService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AiActionConfirmationServiceImpl
        implements AiActionConfirmationService {

    static final String CONFIRMATION = "AI Action Confirmation";
    static final String TOOL_EXECUTION = "AI Tool Execution";

    static final int MAX_ACTION_NAME_LENGTH = 150;
    static final int MAX_DESCRIPTION_LENGTH = 10000;
    static final int MAX_PAYLOAD_LENGTH = 100000;
    static final int MAX_DECISION_REASON_LENGTH = 1000;
    static final int MAX_PAGE_SIZE = 100;

    final AiActionConfirmationRepository aiActionConfirmationRepository;
    final AiToolExecutionRepository aiToolExecutionRepository;
    final AiActionConfirmationMapper aiActionConfirmationMapper;
    final AiToolRegistry aiToolRegistry;
    final SecurityUtils securityUtils;
    final EntityManager entityManager;

    @Value("${ai.confirmation.expiration-minutes:15}")
    int expirationMinutes;

    @Value("${ai.confirmation.expiration-batch-size:100}")
    int expirationBatchSize;

    @Override
    public AiActionConfirmationDto createConfirmation(
            Long associationId,
            Long toolExecutionId,
            String actionName,
            String description,
            String payload) {

        validateConfirmationData(
                actionName,
                description,
                payload
        );

        if (expirationMinutes <= 0) {
            throw new IllegalStateException(
                    "Confirmation expiration must be positive"
            );
        }

        AiToolExecutionEntity execution =
                findOwnedExecutionForUpdate(
                        associationId, toolExecutionId);

        checkConversationActive(execution);
        checkExecutionPending(execution);

        AiToolRegistry.RegisteredTool registeredTool =
                checkActionAuthorization(
                        associationId,
                        execution.getToolName()
                );

        if (!Objects.equals(
                registeredTool.name(), actionName)) {

            throw new IllegalArgumentException(
                    "Action name must match the registered tool"
            );
        }

        if (!Objects.equals(
                registeredTool.description(), description)) {

            throw new IllegalArgumentException(
                    "Action description must match the registered tool"
            );
        }

        if (!Objects.equals(
                execution.getArguments(), payload)) {

            throw new IllegalArgumentException(
                    "Confirmation payload must match tool arguments"
            );
        }

        var existing = aiActionConfirmationRepository
                .findByToolExecutionId(toolExecutionId);

        if (existing.isPresent()) {

            AiActionConfirmationEntity confirmation =
                    existing.get();

            entityManager.refresh(
                    confirmation,
                    LockModeType.PESSIMISTIC_WRITE
            );

            if (!Objects.equals(
                    confirmation.getActionName(), actionName)
                    || !Objects.equals(
                    confirmation.getDescription(), description)
                    || !Objects.equals(
                    confirmation.getPayload(), payload)) {

                throw new IllegalStateException(
                        "A different confirmation already exists"
                );
            }

            LocalDateTime now = LocalDateTime.now();

            if (confirmation.getStatus() == AiActionStatus.PENDING
                    && !confirmation.getExpiresAt().isAfter(now)) {

                expireConfirmation(confirmation, now);

                return persistConfirmation(confirmation);
            }

            return aiActionConfirmationMapper.toDto(confirmation);
        }

        AiActionConfirmationEntity confirmation =
                new AiActionConfirmationEntity();

        confirmation.setToolExecution(execution);
        confirmation.setActionName(registeredTool.name());
        confirmation.setDescription(registeredTool.description());
        confirmation.setPayload(payload);
        confirmation.setStatus(AiActionStatus.PENDING);

        confirmation.setExpiresAt(
                LocalDateTime.now().plusMinutes(expirationMinutes)
        );

        AiActionConfirmationEntity saved =
                aiActionConfirmationRepository.saveAndFlush(
                        confirmation);

        log.info(
                "createConfirmation end ok - id: {}, executionId: {}",
                saved.getId(),
                toolExecutionId
        );

        return aiActionConfirmationMapper.toDto(saved);
    }

    @Override
    public AiActionConfirmationDto decideConfirmation(
            Long associationId,
            Long confirmationId,
            AiActionDecisionRequestDto request) {

        validateDecision(request);

        UserEntity currentUser = securityUtils.getCurrentUser();

        AiActionConfirmationEntity confirmation =
                findOwnedConfirmationForUpdate(
                        associationId, confirmationId);

        AiToolExecutionEntity execution =
                confirmation.getToolExecution();

        LocalDateTime now = LocalDateTime.now();

        checkConfirmationPending(confirmation);
        checkExecutionPending(execution);

        if (!confirmation.getExpiresAt().isAfter(now)) {

            expireConfirmation(confirmation, now);

            return persistConfirmation(confirmation);
        }

        if (Boolean.TRUE.equals(request.getApproved())) {

            checkConversationActive(execution);

            AiToolRegistry.RegisteredTool registeredTool =
                    checkActionAuthorization(
                            associationId,
                            execution.getToolName()
                    );

            checkConfirmationIntegrity(
                    confirmation,
                    execution,
                    registeredTool
            );

            confirmation.setStatus(AiActionStatus.APPROVED);

        } else {

            confirmation.setStatus(AiActionStatus.REJECTED);

            finishPendingExecution(
                    execution,
                    AiToolExecutionStatus.REJECTED,
                    now
            );
        }

        confirmation.setDecidedBy(currentUser);
        confirmation.setDecidedAt(now);

        confirmation.setDecisionReason(
                normalizeDecisionReason(
                        request.getDecisionReason())
        );

        return persistConfirmation(confirmation);
    }

    @Override
    @Transactional(readOnly = true)
    public AiActionConfirmationDto getConfirmationById(
            Long associationId,
            Long confirmationId) {

        AiActionConfirmationEntity confirmation =
                findOwnedConfirmation(
                        associationId, confirmationId);

        return aiActionConfirmationMapper.toDto(confirmation);
    }

    @Override
    @Transactional(readOnly = true)
    public AiActionConfirmationDto getConfirmationByToolExecutionId(
            Long associationId,
            Long toolExecutionId) {

        securityUtils.checkAssociationAccess(associationId);

        Long userId = securityUtils.getCurrentUserId();

        AiActionConfirmationEntity confirmation =
                aiActionConfirmationRepository
                        .findByToolExecutionId(toolExecutionId)
                        .filter(entity ->
                                Objects.equals(
                                        entity.getToolExecution()
                                                .getMessage()
                                                .getConversation()
                                                .getUser()
                                                .getId(),
                                        userId))
                        .filter(entity ->
                                Objects.equals(
                                        entity.getToolExecution()
                                                .getMessage()
                                                .getConversation()
                                                .getAssociation()
                                                .getId(),
                                        associationId))
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        CONFIRMATION,
                                        toolExecutionId));

        return aiActionConfirmationMapper.toDto(confirmation);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AiActionConfirmationDto> getConfirmationsByStatus(
            Long associationId,
            AiActionStatus status,
            Pageable pageable) {

        if (status == null) {
            throw new IllegalArgumentException(
                    "Confirmation status is required"
            );
        }

        securityUtils.checkAssociationAccess(associationId);

        Long userId = securityUtils.getCurrentUserId();

        return aiActionConfirmationRepository
                .findByToolExecutionMessageConversationUserIdAndToolExecutionMessageConversationAssociationIdAndStatusOrderByCreatedAtDesc(
                        userId,
                        associationId,
                        status,
                        normalizePageable(pageable))
                .map(aiActionConfirmationMapper::toDto);
    }

    @Override
    public AiActionConfirmationDto cancelConfirmation(
            Long associationId,
            Long confirmationId) {

        AiActionConfirmationEntity confirmation =
                findOwnedConfirmationForUpdate(
                        associationId, confirmationId);

        checkConfirmationPending(confirmation);

        AiToolExecutionEntity execution =
                confirmation.getToolExecution();

        checkExecutionPending(execution);

        LocalDateTime now = LocalDateTime.now();

        if (!confirmation.getExpiresAt().isAfter(now)) {

            expireConfirmation(confirmation, now);

            return persistConfirmation(confirmation);
        }

        confirmation.setStatus(AiActionStatus.CANCELLED);
        confirmation.setDecidedBy(
                securityUtils.getCurrentUser());
        confirmation.setDecidedAt(now);

        finishPendingExecution(
                execution,
                AiToolExecutionStatus.CANCELLED,
                now
        );

        return persistConfirmation(confirmation);
    }

    @Override
    public int expirePendingConfirmations() {

        if (expirationBatchSize <= 0) {

            throw new IllegalStateException(
                    "Expiration batch size must be positive"
            );
        }

        LocalDateTime now = LocalDateTime.now();

        List<AiActionConfirmationEntity> candidates =
                aiActionConfirmationRepository
                        .findByStatusAndExpiresAtLessThanEqual(
                                AiActionStatus.PENDING,
                                now,
                                PageRequest.of(
                                        0,
                                        expirationBatchSize,
                                        Sort.by(
                                                "toolExecution.id",
                                                "id"
                                        ).ascending()
                                )
                        );

        int expiredCount = 0;

        for (AiActionConfirmationEntity candidate : candidates) {

            Long executionId =
                    candidate.getToolExecution().getId();

            AiToolExecutionEntity execution =
                    aiToolExecutionRepository
                            .findByIdForUpdate(executionId)
                            .orElseThrow(() ->
                                    new ResourceNotFoundException(
                                            TOOL_EXECUTION,
                                            executionId));

            entityManager.refresh(
                    execution,
                    LockModeType.PESSIMISTIC_WRITE
            );

            // Reload the latest state after acquiring the execution lock.
            entityManager.refresh(
                    candidate,
                    LockModeType.PESSIMISTIC_WRITE
            );

            if (candidate.getStatus()
                    != AiActionStatus.PENDING) {
                continue;
            }

            if (candidate.getExpiresAt().isAfter(now)) {
                continue;
            }

            if (execution.getStatus()
                    != AiToolExecutionStatus.PENDING) {
                continue;
            }

            expireConfirmation(candidate, now);

            expiredCount++;
        }

        aiActionConfirmationRepository.flush();

        if (expiredCount > 0) {

            log.info(
                    "expirePendingConfirmations end ok - expired: {}",
                    expiredCount
            );
        }

        return expiredCount;
    }

    /**
     * Enforces the current authorization policy of an action.
     */
    private AiToolRegistry.RegisteredTool checkActionAuthorization(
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

        if (!registeredTool.confirmationRequired()) {

            throw new IllegalStateException(
                    "Tool does not require human confirmation"
            );
        }

        if (registeredTool.scope()
                == AiToolRegistry.ToolScope.ASSOCIATION_ADMIN) {

            securityUtils.checkPermission(
                    associationId,
                    Permission.AI_ADMINISTRATIVE_ACTION_APPROVE
            );
        }

        return registeredTool;
    }

    /**
     * Ensures the approved action matches the persisted execution.
     */
    private void checkConfirmationIntegrity(
            AiActionConfirmationEntity confirmation,
            AiToolExecutionEntity execution,
            AiToolRegistry.RegisteredTool registeredTool) {

        if (!Objects.equals(
                confirmation.getActionName(),
                execution.getToolName())
                || !Objects.equals(
                confirmation.getActionName(),
                registeredTool.name())) {

            throw new IllegalStateException(
                    "Confirmation action does not match the tool"
            );
        }

        if (!Objects.equals(
                confirmation.getPayload(),
                execution.getArguments())) {

            throw new IllegalStateException(
                    "Confirmation payload does not match tool arguments"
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

    private AiActionConfirmationDto persistConfirmation(
            AiActionConfirmationEntity confirmation) {

        AiActionConfirmationEntity saved =
                aiActionConfirmationRepository.saveAndFlush(
                        confirmation);

        log.info(
                "persistConfirmation end ok - id: {}, status: {}",
                saved.getId(),
                saved.getStatus()
        );

        return aiActionConfirmationMapper.toDto(saved);
    }

    private AiActionConfirmationEntity findOwnedConfirmation(
            Long associationId,
            Long confirmationId) {

        securityUtils.checkAssociationAccess(associationId);

        Long userId = securityUtils.getCurrentUserId();

        return aiActionConfirmationRepository
                .findByIdAndToolExecutionMessageConversationUserIdAndToolExecutionMessageConversationAssociationId(
                        confirmationId,
                        userId,
                        associationId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                CONFIRMATION,
                                confirmationId));
    }

    private AiActionConfirmationEntity findOwnedConfirmationForUpdate(
            Long associationId,
            Long confirmationId) {

        AiActionConfirmationEntity confirmation =
                findOwnedConfirmation(
                        associationId, confirmationId);

        // Always lock the tool execution before the confirmation.
        findOwnedExecutionForUpdate(
                associationId,
                confirmation.getToolExecution().getId()
        );

        entityManager.refresh(
                confirmation,
                LockModeType.PESSIMISTIC_WRITE
        );

        checkConfirmationPending(confirmation);

        return confirmation;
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
            AiToolExecutionEntity execution) {

        if (execution.getMessage()
                .getConversation()
                .getStatus() != AiConversationStatus.ACTIVE) {

            throw new IllegalStateException(
                    "Conversation is archived"
            );
        }
    }

    private void checkConfirmationPending(
            AiActionConfirmationEntity confirmation) {

        if (confirmation.getStatus()
                != AiActionStatus.PENDING) {

            throw new AiActionConflictException(
                    "Confirmation is no longer pending"
            );
        }
    }

    private void checkExecutionPending(
            AiToolExecutionEntity execution) {

        if (execution.getStatus()
                != AiToolExecutionStatus.PENDING) {

            throw new AiActionConflictException(
                    "Tool execution is no longer pending"
            );
        }
    }

    private void expireConfirmation(
            AiActionConfirmationEntity confirmation,
            LocalDateTime now) {

        confirmation.setStatus(AiActionStatus.EXPIRED);
        confirmation.setDecidedAt(now);
        confirmation.setDecisionReason(
                "Confirmation expired"
        );

        finishPendingExecution(
                confirmation.getToolExecution(),
                AiToolExecutionStatus.CANCELLED,
                now
        );
    }

    private void finishPendingExecution(
            AiToolExecutionEntity execution,
            AiToolExecutionStatus status,
            LocalDateTime now) {

        execution.setStatus(status);
        execution.setCompletedAt(now);
    }

    private void validateConfirmationData(
            String actionName,
            String description,
            String payload) {

        validateRequiredText(
                actionName,
                MAX_ACTION_NAME_LENGTH,
                "Action name"
        );

        validateRequiredText(
                description,
                MAX_DESCRIPTION_LENGTH,
                "Action description"
        );

        validateRequiredText(
                payload,
                MAX_PAYLOAD_LENGTH,
                "Action payload"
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

        if (value.length() > maxLength) {

            throw new IllegalArgumentException(
                    fieldName + " must not exceed "
                            + maxLength + " characters"
            );
        }
    }

    private void validateDecision(
            AiActionDecisionRequestDto request) {

        if (request == null || request.getApproved() == null) {

            throw new IllegalArgumentException(
                    "Approval decision is required"
            );
        }

        if (request.getDecisionReason() != null
                && request.getDecisionReason().length()
                > MAX_DECISION_REASON_LENGTH) {

            throw new IllegalArgumentException(
                    "Decision reason must not exceed 1000 characters"
            );
        }
    }

    private String normalizeDecisionReason(String reason) {

        return reason == null || reason.isBlank()
                ? null
                : reason.strip();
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