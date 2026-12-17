package gestionAssociations.services;

import gestionAssociations.dto.AiActionDecisionRequestDto;
import gestionAssociations.dto.AiChatRequestDto;
import gestionAssociations.dto.AiChatResponseDto;

import java.util.function.Consumer;

public interface AiChatService {

    /**
     * Processes a user message and orchestrates the AI agent.
     */
    AiChatResponseDto chat(
            Long associationId,
            AiChatRequestDto request
    );

    /**
     * Processes a user message and streams assistant response chunks.
     */
    AiChatResponseDto streamChat(
            Long associationId,
            AiChatRequestDto request,
            Consumer<String> onChunk
    );

    /**
     * Processes a human decision and resumes the agent workflow
     * when appropriate.
     */
    AiChatResponseDto processActionDecision(
            Long associationId,
            Long confirmationId,
            AiActionDecisionRequestDto request
    );
}