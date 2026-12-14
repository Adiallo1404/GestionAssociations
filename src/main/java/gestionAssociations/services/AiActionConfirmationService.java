package gestionAssociations.services;

import gestionAssociations.dto.AiActionConfirmationDto;
import gestionAssociations.dto.AiActionDecisionRequestDto;
import gestionAssociations.enums.AiActionStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface AiActionConfirmationService {

    /**
     * Creates a confirmation request for a pending tool execution.
     *
     * @return the created confirmation
     */
    AiActionConfirmationDto createConfirmation(
            Long associationId,
            Long toolExecutionId,
            String actionName,
            String description,
            String payload
    );

    /**
     * Approves or rejects a pending action confirmation.
     *
     * @return the updated confirmation
     */
    AiActionConfirmationDto decideConfirmation(
            Long associationId,
            Long confirmationId,
            AiActionDecisionRequestDto request
    );

    /**
     * Retrieves an action confirmation from an owned conversation.
     */
    AiActionConfirmationDto getConfirmationById(
            Long associationId,
            Long confirmationId
    );

    /**
     * Retrieves the confirmation associated with a tool execution.
     */
    AiActionConfirmationDto getConfirmationByToolExecutionId(
            Long associationId,
            Long toolExecutionId
    );

    /**
     * Returns paginated confirmations matching the specified status.
     */
    Page<AiActionConfirmationDto> getConfirmationsByStatus(
            Long associationId,
            AiActionStatus status,
            Pageable pageable
    );

    /**
     * Cancels a pending action confirmation.
     */
    AiActionConfirmationDto cancelConfirmation(
            Long associationId,
            Long confirmationId
    );

    /**
     * Expires outdated pending confirmations in a bounded batch.
     *
     * @return the number of expired confirmations
     */
    int expirePendingConfirmations();
}