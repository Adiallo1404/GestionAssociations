package gestionAssociations.services;

import gestionAssociations.dto.AiActionDecisionRequestDto;
import gestionAssociations.dto.AiChatRequestDto;
import gestionAssociations.dto.AiChatResponseDto;

public interface AiChatService {

    /**
     * Processes a user message and orchestrates the AI agent.
     *
     * @param associationId the association ID
     * @param request the chat request
     * @return the assistant response and pending confirmations
     */
    AiChatResponseDto chat(
            Long associationId,
            AiChatRequestDto request
    );

    /**
     * Processes a human decision and resumes the agent workflow
     * when appropriate.
     *
     * @param associationId the association ID
     * @param confirmationId the confirmation ID
     * @param request the human decision
     * @return the assistant response after processing the decision
     */
    AiChatResponseDto processActionDecision(
            Long associationId,
            Long confirmationId,
            AiActionDecisionRequestDto request
    );
}