package gestionAssociations.controllers;

import gestionAssociations.dto.AiConversationDto;
import gestionAssociations.dto.AiMessageDto;
import gestionAssociations.dto.filter.AiConversationFilter;
import gestionAssociations.enums.AiConversationStatus;
import gestionAssociations.services.AiConversationService;
import gestionAssociations.services.AiMessageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.converters.models.PageableAsQueryParam;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/v1/associations/{associationId}/ai/conversations")
@Tag(
        name = "AI Conversation Controller",
        description = "Endpoints for managing AI conversations and message history"
)
@RequiredArgsConstructor
public class AiConversationController {

    final AiConversationService aiConversationService;
    final AiMessageService aiMessageService;

    @Operation(summary = "Create an AI conversation")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Conversation created"),
            @ApiResponse(responseCode = "400", description = "Invalid request"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Association not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public AiConversationDto createConversation(
            @Parameter(description = "Association ID", required = true)
            @PathVariable("associationId") Long associationId,

            @Parameter(description = "Conversation title")
            @RequestParam(value = "title", required = false) String title) {

        return aiConversationService.createConversation(
                associationId,
                title
        );
    }

    @Operation(summary = "Get an AI conversation by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Conversation found"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Conversation not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping(
            value = "/{conversationId}",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public AiConversationDto getConversationById(
            @Parameter(description = "Association ID", required = true)
            @PathVariable("associationId") Long associationId,

            @Parameter(description = "Conversation ID", required = true)
            @PathVariable("conversationId") Long conversationId) {

        return aiConversationService.getConversationById(
                associationId,
                conversationId
        );
    }

    @Operation(summary = "List AI conversations with filters")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Conversations retrieved"),
            @ApiResponse(responseCode = "400", description = "Invalid filters"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @PageableAsQueryParam
    public Page<AiConversationDto> getConversationsByFilters(
            @Parameter(description = "Association ID", required = true)
            @PathVariable("associationId") Long associationId,

            @Parameter(description = "Filter by conversation title")
            @RequestParam(value = "title", required = false) String title,

            @Parameter(description = "Filter by conversation status")
            @RequestParam(value = "status", required = false)
            AiConversationStatus status,

            @Parameter(description = "Filter conversations created from this date (ISO 8601)")
            @RequestParam(value = "createdAtFrom", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime createdAtFrom,

            @Parameter(description = "Filter conversations created up to this date (ISO 8601)")
            @RequestParam(value = "createdAtTo", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime createdAtTo,

            @Parameter(hidden = true) Pageable pageable) {

        AiConversationFilter filter = new AiConversationFilter();

        filter.setTitle(title);
        filter.setStatus(status);
        filter.setCreatedAtFrom(createdAtFrom);
        filter.setCreatedAtTo(createdAtTo);

        return aiConversationService.getConversationsByFilters(
                associationId,
                filter,
                pageable
        );
    }

    @Operation(summary = "Rename an AI conversation")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Conversation renamed"),
            @ApiResponse(responseCode = "400", description = "Invalid title"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Conversation not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PatchMapping(
            value = "/{conversationId}/title",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public AiConversationDto renameConversation(
            @Parameter(description = "Association ID", required = true)
            @PathVariable("associationId") Long associationId,

            @Parameter(description = "Conversation ID", required = true)
            @PathVariable("conversationId") Long conversationId,

            @Parameter(description = "New conversation title", required = true)
            @RequestParam("title") String title) {

        return aiConversationService.renameConversation(
                associationId,
                conversationId,
                title
        );
    }

    @Operation(summary = "Archive an AI conversation")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Conversation archived"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Conversation not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PatchMapping(
            value = "/{conversationId}/archive",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public AiConversationDto archiveConversation(
            @Parameter(description = "Association ID", required = true)
            @PathVariable("associationId") Long associationId,

            @Parameter(description = "Conversation ID", required = true)
            @PathVariable("conversationId") Long conversationId) {

        return aiConversationService.archiveConversation(
                associationId,
                conversationId
        );
    }

    @Operation(summary = "Restore an archived AI conversation")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Conversation restored"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Conversation not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PatchMapping(
            value = "/{conversationId}/restore",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public AiConversationDto restoreConversation(
            @Parameter(description = "Association ID", required = true)
            @PathVariable("associationId") Long associationId,

            @Parameter(description = "Conversation ID", required = true)
            @PathVariable("conversationId") Long conversationId) {

        return aiConversationService.restoreConversation(
                associationId,
                conversationId
        );
    }

    @Operation(summary = "Get AI conversation messages")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Messages retrieved"),
            @ApiResponse(responseCode = "400", description = "Invalid pagination parameters"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Conversation not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping(
            value = "/{conversationId}/messages",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    @PageableAsQueryParam
    public Page<AiMessageDto> getConversationMessages(
            @Parameter(description = "Association ID", required = true)
            @PathVariable("associationId") Long associationId,

            @Parameter(description = "Conversation ID", required = true)
            @PathVariable("conversationId") Long conversationId,

            @Parameter(hidden = true) Pageable pageable) {

        return aiMessageService.getConversationMessages(
                associationId,
                conversationId,
                pageable
        );
    }

    @Operation(summary = "Get an AI conversation message by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Message found"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Conversation or message not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping(
            value = "/{conversationId}/messages/{messageId}",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public AiMessageDto getMessageById(
            @Parameter(description = "Association ID", required = true)
            @PathVariable("associationId") Long associationId,

            @Parameter(description = "Conversation ID", required = true)
            @PathVariable("conversationId") Long conversationId,

            @Parameter(description = "Message ID", required = true)
            @PathVariable("messageId") Long messageId) {

        return aiMessageService.getMessageById(
                associationId,
                conversationId,
                messageId
        );
    }
}