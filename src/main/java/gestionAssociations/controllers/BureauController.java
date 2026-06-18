package gestionAssociations.controllers;

import gestionAssociations.dto.BureauDto;
import gestionAssociations.services.BureauService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v1/bureaux")
@Tag(name = "Bureau Controller", description = "Endpoints for managing bureau entries")
@RequiredArgsConstructor
public class BureauController {

    final BureauService bureauService;

    // Core CRUD

    @Operation(summary = "Create a bureau entry")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Bureau entry created"),
            @ApiResponse(responseCode = "400", description = "Invalid request"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "409", description = "Member already holds an active position"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public BureauDto createBureau(@Valid @RequestBody BureauDto dto) {
        return bureauService.createBureau(dto);
    }

    @Operation(summary = "Update a bureau entry")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Bureau entry updated"),
            @ApiResponse(responseCode = "400", description = "Invalid request"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Bureau entry not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public BureauDto updateBureau(
            @Parameter(description = "Bureau ID", required = true)
            @PathVariable("id") Long id,
            @Valid @RequestBody BureauDto dto) {
        return bureauService.updateBureau(id, dto);
    }

    @Operation(summary = "Get a bureau entry by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Bureau entry found"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Bureau entry not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public BureauDto getBureauById(
            @Parameter(description = "Bureau ID", required = true)
            @PathVariable("id") Long id) {
        return bureauService.getBureauById(id);
    }

    @Operation(summary = "Delete a bureau entry")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Bureau entry deleted"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Bureau entry not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @DeleteMapping(value = "/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteBureau(
            @Parameter(description = "Bureau ID", required = true)
            @PathVariable("id") Long id) {
        bureauService.deleteBureau(id);
    }

    // Read by association

    @Operation(summary = "Get all bureau entries for a given association")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Bureau entries retrieved"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Association not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping(value = "/associations/{associationId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<BureauDto> getBureauByAssociation(
            @Parameter(description = "Association ID", required = true)
            @PathVariable("associationId") Long associationId) {
        return bureauService.getBureauByAssociation(associationId);
    }

    @Operation(summary = "Get active bureau entries for a given association")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Active bureau entries retrieved"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Association not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping(value = "/associations/{associationId}/active", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<BureauDto> getBureauActifByAssociation(
            @Parameter(description = "Association ID", required = true)
            @PathVariable("associationId") Long associationId) {
        return bureauService.getBureauActifByAssociation(associationId);
    }

    // Read by member

    @Operation(summary = "Get all bureau entries for a given member")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Bureau entries retrieved"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Member not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping(value = "/members/{memberId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<BureauDto> getBureauByMembre(
            @Parameter(description = "Member ID", required = true)
            @PathVariable("memberId") Long memberId) {
        return bureauService.getBureauByMembre(memberId);
    }

    // Status management

    @Operation(summary = "Close a bureau entry")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Bureau entry closed"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Bureau entry not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PatchMapping(value = "/{id}/close", produces = MediaType.APPLICATION_JSON_VALUE)
    public BureauDto closeBureau(
            @Parameter(description = "Bureau ID", required = true)
            @PathVariable("id") Long id) {
        return bureauService.closeBureau(id);
    }
}