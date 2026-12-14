package gestionAssociations.controllers;

import gestionAssociations.dto.AiToolExecutionDto;
import gestionAssociations.services.AiToolExecutionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.converters.models.PageableAsQueryParam;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v1/associations/{associationId}/ai")
@Tag(name = "AI Tool Execution Controller", description = "Endpoints for monitoring and auditing AI tool executions")
@RequiredArgsConstructor
public class AiToolExecutionController {

    final AiToolExecutionService aiToolExecutionService;

    @Operation(summary = "Get an AI tool execution by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Tool execution found"),
            @ApiResponse(responseCode = "400", description = "Invalid request"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Tool execution not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping(
            value = "/tool-executions/{executionId}",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public AiToolExecutionDto getToolExecutionById(
            @Parameter(description = "Association ID", required = true)
            @PathVariable("associationId") Long associationId,

            @Parameter(description = "Tool execution ID", required = true)
            @PathVariable("executionId") Long executionId) {

        return aiToolExecutionService.getToolExecutionById(
                associationId,
                executionId
        );
    }

    @Operation(summary = "Get AI tool executions for a conversation")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Tool executions retrieved"),
            @ApiResponse(responseCode = "400", description = "Invalid request"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Conversation not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping(
            value = "/conversations/{conversationId}/tool-executions",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    @PageableAsQueryParam
    public Page<AiToolExecutionDto> getConversationToolExecutions(
            @Parameter(description = "Association ID", required = true)
            @PathVariable("associationId") Long associationId,

            @Parameter(description = "Conversation ID", required = true)
            @PathVariable("conversationId") Long conversationId,

            @Parameter(hidden = true) Pageable pageable) {

        return aiToolExecutionService.getConversationToolExecutions(
                associationId,
                conversationId,
                pageable
        );
    }

    @Operation(summary = "Get AI tool executions for a message")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Tool executions retrieved"),
            @ApiResponse(responseCode = "400", description = "Invalid request"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Conversation or message not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping(
            value = "/conversations/{conversationId}/messages/{messageId}/tool-executions",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public List<AiToolExecutionDto> getMessageToolExecutions(
            @Parameter(description = "Association ID", required = true)
            @PathVariable("associationId") Long associationId,

            @Parameter(description = "Conversation ID", required = true)
            @PathVariable("conversationId") Long conversationId,

            @Parameter(description = "Message ID", required = true)
            @PathVariable("messageId") Long messageId) {

        return aiToolExecutionService.getMessageToolExecutions(
                associationId,
                conversationId,
                messageId
        );
    }
}