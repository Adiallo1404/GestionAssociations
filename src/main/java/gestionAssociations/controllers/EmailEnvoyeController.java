package gestionAssociations.controllers;

import gestionAssociations.dto.EmailEnvoyeDto;
import gestionAssociations.dto.filter.EmailEnvoyeFilter;
import gestionAssociations.services.EmailEnvoyeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springdoc.core.converters.models.PageableAsQueryParam;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/emails-envoyes")
@Tag(name = "EmailEnvoye", description = "Endpoints for managing sent emails")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EmailEnvoyeController {

    EmailEnvoyeService emailEnvoyeService;

    // Back-office email sending (authenticated)

    @Operation(summary = "Send and record an email from the back-office")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Email sent and recorded"),
            @ApiResponse(responseCode = "400", description = "Invalid request body"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Association not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public EmailEnvoyeDto sendEmail(@Valid @RequestBody EmailEnvoyeDto dto) {
        return emailEnvoyeService.sendEmail(dto);
    }

    // Public contact form (unauthenticated)

    @Operation(summary = "Send a message from the public contact form")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Message sent and recorded"),
            @ApiResponse(responseCode = "400", description = "Invalid request body"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping(value = "/contact", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public EmailEnvoyeDto sendContactEmail(@Valid @RequestBody EmailEnvoyeDto dto) {
        return emailEnvoyeService.sendContactEmail(dto);
    }

    // Read operations

    @Operation(summary = "Get an email by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Email found"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Email not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public EmailEnvoyeDto getEmailById(
            @Parameter(description = "Email ID", required = true)
            @PathVariable("id") Long id) {
        return emailEnvoyeService.getEmailById(id);
    }

    @Operation(summary = "List emails with filters")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "List retrieved"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @PageableAsQueryParam
    public Page<EmailEnvoyeDto> getEmailsByFilters(
            @Parameter(description = "Filter by sender name")
            @RequestParam(required = false) String nomExpediteur,
            @Parameter(description = "Filter by recipient")
            @RequestParam(required = false) String destinataire,
            @Parameter(description = "Filter by subject")
            @RequestParam(required = false) String sujet,
            @Parameter(description = "Filter by send status (SUCCES or ECHEC)")
            @RequestParam(required = false) String statutEnvoi,
            @Parameter(description = "Filter by association ID")
            @RequestParam(required = false) Long associationId,
            @Parameter(hidden = true) Pageable pageable) {

        EmailEnvoyeFilter filter = EmailEnvoyeFilter.builder()
                .nomExpediteur(nomExpediteur)
                .destinataire(destinataire)
                .sujet(sujet)
                .statutEnvoi(statutEnvoi)
                .associationId(associationId)
                .build();

        return emailEnvoyeService.getEmailsByFilters(filter, pageable);
    }

    // Delete operations

    @Operation(summary = "Delete an email by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Email deleted"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Email not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @DeleteMapping(value = "/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteEmail(
            @Parameter(description = "Email ID", required = true)
            @PathVariable("id") Long id) {
        emailEnvoyeService.deleteEmail(id);
    }
}