package gestionAssociations.controllers;

import gestionAssociations.dto.AiActionConfirmationDto;
import gestionAssociations.dto.AiActionDecisionRequestDto;
import gestionAssociations.dto.AiChatResponseDto;
import gestionAssociations.enums.AiActionStatus;
import gestionAssociations.services.AiActionConfirmationService;
import gestionAssociations.services.AiChatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.converters.models.PageableAsQueryParam;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/associations/{associationId}/ai/confirmations")
@Tag(
        name = "AI Action Confirmation Controller",
        description = "Endpoints for reviewing and confirming AI agent actions"
)
@RequiredArgsConstructor
public class AiActionConfirmationController {

    final AiActionConfirmationService aiActionConfirmationService;
    final AiChatService aiChatService;

    @Operation(summary = "Get an AI action confirmation by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Confirmation found"),
            @ApiResponse(responseCode = "400", description = "Invalid request"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Confirmation not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping(
            value = "/{confirmationId}",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public AiActionConfirmationDto getConfirmationById(
            @Parameter(description = "Association ID", required = true)
            @PathVariable("associationId") Long associationId,

            @Parameter(description = "Confirmation ID", required = true)
            @PathVariable("confirmationId") Long confirmationId) {

        return aiActionConfirmationService.getConfirmationById(
                associationId,
                confirmationId
        );
    }

    @Operation(summary = "List AI action confirmations by status")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Confirmations retrieved"),
            @ApiResponse(responseCode = "400", description = "Invalid request"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @PageableAsQueryParam
    public Page<AiActionConfirmationDto> getConfirmationsByStatus(
            @Parameter(description = "Association ID", required = true)
            @PathVariable("associationId") Long associationId,

            @Parameter(description = "Filter by confirmation status")
            @RequestParam(value = "status", defaultValue = "PENDING")
            AiActionStatus status,

            @Parameter(hidden = true) Pageable pageable) {

        return aiActionConfirmationService.getConfirmationsByStatus(
                associationId,
                status,
                pageable
        );
    }

    @Operation(summary = "Approve or reject an AI agent action")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Action decision processed"),
            @ApiResponse(responseCode = "400", description = "Invalid decision request"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Confirmation not found"),
            @ApiResponse(responseCode = "409", description = "Action is no longer pending"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping(
            value = "/{confirmationId}/decision",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public AiChatResponseDto decideConfirmation(
            @Parameter(description = "Association ID", required = true)
            @PathVariable("associationId") Long associationId,

            @Parameter(description = "Confirmation ID", required = true)
            @PathVariable("confirmationId") Long confirmationId,

            @Valid @RequestBody AiActionDecisionRequestDto request) {

        return aiChatService.processActionDecision(
                associationId,
                confirmationId,
                request
        );
    }

    @Operation(summary = "Cancel a pending AI action confirmation")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Confirmation cancelled"),
            @ApiResponse(responseCode = "400", description = "Invalid request"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Confirmation not found"),
            @ApiResponse(responseCode = "409", description = "Confirmation is no longer pending"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PatchMapping(
            value = "/{confirmationId}/cancel",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public AiActionConfirmationDto cancelConfirmation(
            @Parameter(description = "Association ID", required = true)
            @PathVariable("associationId") Long associationId,

            @Parameter(description = "Confirmation ID", required = true)
            @PathVariable("confirmationId") Long confirmationId) {

        return aiActionConfirmationService.cancelConfirmation(
                associationId,
                confirmationId
        );
    }
}