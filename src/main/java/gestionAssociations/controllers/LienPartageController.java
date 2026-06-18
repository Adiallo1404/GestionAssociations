package gestionAssociations.controllers;

import gestionAssociations.dto.LienPartageDto;
import gestionAssociations.services.LienPartageService;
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
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/liens-partage")
@Tag(name = "LienPartage", description = "Endpoints for managing shared links")
@RequiredArgsConstructor
public class LienPartageController {

    private final LienPartageService lienPartageService;

    @Operation(summary = "Create a shared link")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Shared link created"),
            @ApiResponse(responseCode = "400", description = "Invalid request body"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Document not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public LienPartageDto createLien(@Valid @RequestBody LienPartageDto dto) {
        return lienPartageService.createLien(dto);
    }

    @Operation(summary = "Get a shared link by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Shared link found"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Shared link not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public LienPartageDto getLienById(
            @Parameter(description = "Shared link ID", required = true)
            @PathVariable("id") Long id) {
        return lienPartageService.getLienById(id);
    }

    @Operation(summary = "Get a shared link by token")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Shared link found"),
            @ApiResponse(responseCode = "404", description = "Shared link not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping(value = "/token/{token}", produces = MediaType.APPLICATION_JSON_VALUE)
    public LienPartageDto getLienByToken(
            @Parameter(description = "Shared link token", required = true)
            @PathVariable("token") String token) {
        return lienPartageService.getLienByToken(token);
    }

    @Operation(summary = "List shared links with filters")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "List retrieved"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @PageableAsQueryParam
    public Page<LienPartageDto> getLiensByFilters(
            @Parameter(description = "Filter by document ID") @RequestParam(required = false) Long documentId,
            @Parameter(description = "Filter by creator ID") @RequestParam(required = false) Long creeParId,
            @Parameter(description = "Filter by active status") @RequestParam(required = false) Boolean actif,
            @Parameter(hidden = true) Pageable pageable) {
        return lienPartageService.getLiensByFilters(documentId, creeParId, actif, pageable);
    }

    @Operation(summary = "Delete a shared link by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Shared link deleted"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Shared link not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteLien(
            @Parameter(description = "Shared link ID", required = true)
            @PathVariable("id") Long id) {
        lienPartageService.deleteLien(id);
    }
}