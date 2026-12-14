package gestionAssociations.ai.tool;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import gestionAssociations.dto.AiActionConfirmationDto;
import gestionAssociations.dto.AiToolExecutionDto;
import gestionAssociations.entity.AiToolExecutionEntity;
import gestionAssociations.enums.AiActionStatus;
import gestionAssociations.enums.AiToolExecutionStatus;
import gestionAssociations.enums.Permission;
import gestionAssociations.exception.ResourceNotFoundException;
import gestionAssociations.repository.AiToolExecutionRepository;
import gestionAssociations.security.SecurityUtils;
import gestionAssociations.services.AiActionConfirmationService;
import gestionAssociations.services.AiToolExecutionService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@Slf4j
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AiToolExecutor {

    static final int MAX_ARGUMENTS_LENGTH = 100000;
    static final int MAX_RESULT_LENGTH = 100000;

    AiToolRegistry aiToolRegistry;
    AiToolExecutionService aiToolExecutionService;
    AiActionConfirmationService aiActionConfirmationService;
    AiToolExecutionRepository aiToolExecutionRepository;
    SecurityUtils securityUtils;
    ObjectMapper objectMapper;
    TransactionTemplate transactionTemplate;
    ReminderTools reminderTools;

    /**
     * Processes an authorized tool call proposed by the AI model.
     */
    public ToolExecutionResult execute(
            Long associationId,
            Long conversationId,
            Long messageId,
            String toolName,
            String toolCallId,
            String arguments) {

        Long userId = securityUtils.getCurrentUserId();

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

        validateArguments(arguments);

        if (reminderTools.isReminder(toolName)) {

            if (!registeredTool.confirmationRequired()) {

                throw new IllegalStateException(
                        "Reminder requires human confirmation"
                );
            }

            // Resolve recipients before requesting human confirmation.
            arguments = reminderTools.prepareReminder(
                    associationId,
                    toolName,
                    parseArguments(arguments)
            ).toString();

            validateArguments(arguments);
        }

        AiToolExecutionDto execution =
                aiToolExecutionService.createToolExecution(
                        associationId,
                        conversationId,
                        messageId,
                        toolName,
                        toolCallId,
                        arguments
                );

        if (execution.getStatus()
                != AiToolExecutionStatus.PENDING) {

            return new ToolExecutionResult(
                    execution,
                    null,
                    null
            );
        }

        if (registeredTool.confirmationRequired()) {

            AiActionConfirmationDto confirmation =
                    aiActionConfirmationService.createConfirmation(
                            associationId,
                            execution.getId(),
                            registeredTool.name(),
                            registeredTool.description(),
                            arguments
                    );

            return new ToolExecutionResult(
                    execution,
                    confirmation,
                    null
            );
        }

        return executeRegisteredTool(
                associationId,
                userId,
                execution.getId(),
                registeredTool,
                arguments
        );
    }

    /**
     * Executes a previously approved action using persisted arguments.
     */
    public ToolExecutionResult executeApprovedAction(
            Long associationId,
            Long confirmationId) {

        Long userId = securityUtils.getCurrentUserId();

        securityUtils.checkPermission(
                associationId,
                Permission.AI_CHAT
        );

        AiActionConfirmationDto confirmation =
                aiActionConfirmationService.getConfirmationById(
                        associationId,
                        confirmationId
                );

        if (confirmation.getStatus()
                != AiActionStatus.APPROVED) {

            throw new IllegalStateException(
                    "Action confirmation is not approved"
            );
        }

        if (!Objects.equals(
                confirmation.getDecidedById(),
                userId)) {

            throw new IllegalStateException(
                    "Action was not approved by the current user"
            );
        }

        if (confirmation.getExpiresAt() == null
                || !confirmation.getExpiresAt()
                .isAfter(LocalDateTime.now())) {

            throw new IllegalStateException(
                    "Action confirmation has expired"
            );
        }

        ToolExecutionSnapshot snapshot =
                loadExecutionSnapshot(
                        associationId,
                        userId,
                        confirmation.getToolExecutionId()
                );

        AiToolRegistry.RegisteredTool registeredTool =
                aiToolRegistry.getTool(snapshot.toolName());

        if (!registeredTool.confirmationRequired()) {

            throw new IllegalStateException(
                    "Tool confirmation policy has changed"
            );
        }

        if (!Objects.equals(
                confirmation.getActionName(),
                registeredTool.name())) {

            throw new IllegalStateException(
                    "Approved action does not match the registered tool"
            );
        }

        // Recheck permissions after human approval.
        aiToolRegistry.checkAuthorization(
                registeredTool.name(),
                associationId
        );

        checkAdministrativeApproval(
                associationId,
                registeredTool
        );

        validateArguments(snapshot.arguments());

        return executeRegisteredTool(
                associationId,
                userId,
                snapshot.id(),
                registeredTool,
                snapshot.arguments()
        );
    }

    /**
     * Executes a registered callback after claiming the execution.
     */
    private ToolExecutionResult executeRegisteredTool(
            Long associationId,
            Long userId,
            Long executionId,
            AiToolRegistry.RegisteredTool registeredTool,
            String arguments) {

        securityUtils.checkPermission(
                associationId,
                Permission.AI_CHAT
        );

        aiToolRegistry.checkAuthorization(
                registeredTool.name(),
                associationId
        );

        checkAdministrativeApproval(
                associationId,
                registeredTool
        );

        aiToolExecutionService.startExecution(
                associationId,
                executionId
        );

        String result;

        try {

            // Recheck authorization before invoking the callback.
            aiToolRegistry.checkAuthorization(
                    registeredTool.name(),
                    associationId
            );

            checkAdministrativeApproval(
                    associationId,
                    registeredTool
            );

            Map<String, Object> context = new HashMap<>(
                    Map.of(
                            "associationId", associationId,
                            "userId", userId,
                            "executionId", executionId
                    )
            );

            String callbackArguments = arguments;

            if (reminderTools.isReminder(
                    registeredTool.name())) {

                if (!registeredTool.confirmationRequired()) {

                    throw new IllegalStateException(
                            "Reminder requires human confirmation"
                    );
                }

                ObjectNode payload =
                        parseArguments(arguments);

                JsonNode recipients =
                        payload.remove("approvedRecipients");

                if (recipients == null
                        || !recipients.isArray()
                        || recipients.isEmpty()) {

                    throw new IllegalStateException(
                            "Approved recipients are missing"
                    );
                }

                // Pass approved recipients through trusted context.
                context.put(
                        "approvedRecipients",
                        recipients
                );

                callbackArguments = payload.toString();
            }

            ToolContext toolContext =
                    new ToolContext(context);

            result = registeredTool.callback().call(
                    callbackArguments,
                    toolContext
            );

            validateResult(result);

        } catch (RuntimeException exception) {

            log.warn(
                    "AI tool execution failed - associationId: {}, executionId: {}, tool: {}, exceptionType: {}",
                    associationId,
                    executionId,
                    registeredTool.name(),
                    exception.getClass().getSimpleName()
            );

            AiToolExecutionDto failedExecution =
                    aiToolExecutionService.failExecution(
                            associationId,
                            executionId,
                            "Tool execution failed"
                    );

            return new ToolExecutionResult(
                    failedExecution,
                    null,
                    null
            );
        }

        AiToolExecutionDto completedExecution =
                aiToolExecutionService.completeExecution(
                        associationId,
                        executionId,
                        result
                );

        log.info(
                "AI tool execution end ok - executionId: {}, tool: {}",
                executionId,
                registeredTool.name()
        );

        return new ToolExecutionResult(
                completedExecution,
                null,
                result
        );
    }

    /**
     * Enforces approval permissions for administrative actions.
     */
    private void checkAdministrativeApproval(
            Long associationId,
            AiToolRegistry.RegisteredTool registeredTool) {

        if (registeredTool.confirmationRequired()
                && registeredTool.scope()
                == AiToolRegistry.ToolScope.ASSOCIATION_ADMIN) {

            securityUtils.checkPermission(
                    associationId,
                    Permission.AI_ADMINISTRATIVE_ACTION_APPROVE
            );
        }
    }

    /**
     * Loads persisted execution arguments within a short transaction.
     */
    private ToolExecutionSnapshot loadExecutionSnapshot(
            Long associationId,
            Long userId,
            Long executionId) {

        return Objects.requireNonNull(
                transactionTemplate.execute(status -> {

                    AiToolExecutionEntity execution =
                            aiToolExecutionRepository
                                    .findByIdAndMessageConversationUserIdAndMessageConversationAssociationId(
                                            executionId,
                                            userId,
                                            associationId
                                    )
                                    .orElseThrow(() ->
                                            new ResourceNotFoundException(
                                                    "AI Tool Execution",
                                                    executionId
                                            )
                                    );

                    if (execution.getStatus()
                            != AiToolExecutionStatus.PENDING) {

                        throw new IllegalStateException(
                                "Tool execution is no longer pending"
                        );
                    }

                    return new ToolExecutionSnapshot(
                            execution.getId(),
                            execution.getToolName(),
                            execution.getArguments()
                    );
                })
        );
    }

    private void validateArguments(String arguments) {

        if (arguments == null || arguments.isBlank()) {

            throw new IllegalArgumentException(
                    "Tool arguments are required"
            );
        }

        if (arguments.length() > MAX_ARGUMENTS_LENGTH) {

            throw new IllegalArgumentException(
                    "Tool arguments exceed the maximum allowed length"
            );
        }

        try {

            JsonNode jsonNode = objectMapper.reader()
                    .with(
                            DeserializationFeature
                                    .FAIL_ON_TRAILING_TOKENS
                    )
                    .with(
                            DeserializationFeature
                                    .FAIL_ON_READING_DUP_TREE_KEY
                    )
                    .readTree(arguments);

            if (jsonNode == null || !jsonNode.isObject()) {

                throw new IllegalArgumentException(
                        "Tool arguments must be a JSON object"
                );
            }

        } catch (JsonProcessingException exception) {

            throw new IllegalArgumentException(
                    "Invalid tool arguments JSON"
            );
        }
    }

    private ObjectNode parseArguments(String arguments) {

        validateArguments(arguments);

        try {

            return (ObjectNode) objectMapper.readTree(arguments);

        } catch (JsonProcessingException exception) {

            throw new IllegalArgumentException(
                    "Invalid tool arguments JSON",
                    exception
            );
        }
    }

    private void validateResult(String result) {

        if (result == null || result.isBlank()) {

            throw new IllegalStateException(
                    "Tool returned an empty result"
            );
        }

        if (result.length() > MAX_RESULT_LENGTH) {

            throw new IllegalStateException(
                    "Tool result exceeds the maximum allowed length"
            );
        }
    }

    /**
     * Contains the execution result or pending human confirmation.
     */
    public record ToolExecutionResult(
            AiToolExecutionDto execution,
            AiActionConfirmationDto confirmation,
            String result
    ) {

        public boolean requiresConfirmation() {

            return confirmation != null
                    && confirmation.getStatus()
                    == AiActionStatus.PENDING;
        }

        public boolean isSuccessful() {

            return execution != null
                    && execution.getStatus()
                    == AiToolExecutionStatus.SUCCESS;
        }
    }

    private record ToolExecutionSnapshot(
            Long id,
            String toolName,
            String arguments
    ) {
    }
}