package gestionAssociations.services;

import gestionAssociations.dto.AiToolExecutionDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface AiToolExecutionService {

    /**
     * Registers a new tool execution.
     *
     * @return the pending tool execution
     */
    AiToolExecutionDto createToolExecution(Long associationId, Long conversationId, Long messageId, String toolName, String toolCallId, String arguments);

    /**
     * Marks a pending tool execution as running.
     */
    AiToolExecutionDto startExecution(Long associationId, Long executionId
    );

    /**
     * Marks a running tool execution as successful.
     */
    AiToolExecutionDto completeExecution(Long associationId, Long executionId, String result);

    /**
     * Marks a running tool execution as failed.
     */
    AiToolExecutionDto failExecution(Long associationId, Long executionId, String errorMessage);

    /**
     * Marks a pending tool execution as rejected.
     */
    AiToolExecutionDto rejectExecution(Long associationId, Long executionId);

    /**
     * Cancels a pending tool execution.
     */
    AiToolExecutionDto cancelExecution( Long associationId, Long executionId);

    /**
     * Retrieves a tool execution from an owned conversation.
     */
    AiToolExecutionDto getToolExecutionById(Long associationId, Long executionId);

    /**
     * Returns tool executions associated with a message.
     */
    List<AiToolExecutionDto> getMessageToolExecutions(Long associationId, Long conversationId, Long messageId);

    /**
     * Returns paginated tool executions for a conversation.
     */
    Page<AiToolExecutionDto> getConversationToolExecutions(Long associationId, Long conversationId, Pageable pageable);
}