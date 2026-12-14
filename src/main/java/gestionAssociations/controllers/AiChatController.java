package gestionAssociations.controllers;

import gestionAssociations.dto.AiChatRequestDto;
import gestionAssociations.dto.AiChatResponseDto;
import gestionAssociations.services.AiChatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/associations/{associationId}/ai/chat")
@Tag(name = "AI Chat Controller", description = "Endpoints for interacting with the association AI agent")
@RequiredArgsConstructor
public class AiChatController {

    final AiChatService aiChatService;

    @Operation(summary = "Send a message to the AI agent")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "AI response generated"),
            @ApiResponse(responseCode = "400", description = "Invalid request"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Association or conversation not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping(
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public AiChatResponseDto chat(
            @Parameter(description = "Association ID", required = true)
            @PathVariable("associationId") Long associationId,

            @Valid @RequestBody AiChatRequestDto request) {

        return aiChatService.chat(associationId, request);
    }
}