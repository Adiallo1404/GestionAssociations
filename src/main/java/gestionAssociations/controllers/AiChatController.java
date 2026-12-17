package gestionAssociations.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import gestionAssociations.dto.AiChatRequestDto;
import gestionAssociations.dto.AiChatResponseDto;
import gestionAssociations.services.AiChatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/v1/associations/{associationId}/ai/chat")
@Tag(
        name = "AI Chat Controller",
        description = "Endpoints for interacting with the association AI agent"
)
@RequiredArgsConstructor
public class AiChatController {

    private final AiChatService aiChatService;
    private final ObjectMapper objectMapper;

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

    @Operation(summary = "Stream an AI agent response in real time")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "AI response stream"),
            @ApiResponse(responseCode = "400", description = "Invalid request"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Association or conversation not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping(
            value = "/stream",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.TEXT_EVENT_STREAM_VALUE
    )
    public void streamChat(
            @Parameter(description = "Association ID", required = true)
            @PathVariable("associationId") Long associationId,

            @Valid @RequestBody AiChatRequestDto request,

            HttpServletResponse response) throws IOException {

        response.setContentType(MediaType.TEXT_EVENT_STREAM_VALUE);
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Cache-Control", "no-cache, no-transform");
        response.setHeader("X-Accel-Buffering", "no");

        try {

            AiChatResponseDto result = aiChatService.streamChat(
                    associationId,
                    request,
                    chunk -> {
                        if (chunk != null && !chunk.isEmpty()) {
                            sendEvent(
                                    response,
                                    "chunk",
                                    Map.of("content", chunk)
                            );
                        }
                    }
            );

            sendEvent(response, "complete", result);

        } catch (UncheckedIOException exception) {

            log.debug(
                    "AI streaming connection interrupted - associationId: {}",
                    associationId
            );

            if (!response.isCommitted()) {
                throw exception.getCause();
            }

        } catch (RuntimeException exception) {

            if (!response.isCommitted()) {

                response.reset();

                throw exception;
            }

            log.error(
                    "AI streaming failed - associationId: {}",
                    associationId,
                    exception
            );

            sendEvent(
                    response,
                    "error",
                    Map.of(
                            "message",
                            "Unable to complete the AI response"
                    )
            );
        }
    }

    /**
     * Serializes and flushes a server-sent event.
     */
    private void sendEvent(
            HttpServletResponse response,
            String event,
            Object data) {

        try {

            String payload =
                    objectMapper.writeValueAsString(data);

            response.getWriter().write(
                    "event: " + event + "\n"
                            + "data: " + payload + "\n\n"
            );

            response.flushBuffer();

            if (response.getWriter().checkError()) {

                throw new IOException(
                        "AI streaming connection closed"
                );
            }

        } catch (IOException exception) {

            throw new UncheckedIOException(exception);
        }
    }
}