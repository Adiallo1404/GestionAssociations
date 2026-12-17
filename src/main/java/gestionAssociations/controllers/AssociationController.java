package gestionAssociations.controllers;

import gestionAssociations.dto.AssociationDto;
import gestionAssociations.dto.filter.AssociationFilter;
import gestionAssociations.services.AssociationService;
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
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/v1/associations")
@Tag(name = "Association Controller", description = "Endpoints for managing associations")
@RequiredArgsConstructor
public class AssociationController {

    final AssociationService associationService;

    @Operation(summary = "Create an association")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Association created"),
            @ApiResponse(responseCode = "400", description = "Invalid request"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public AssociationDto createAssociation(@Valid @RequestBody AssociationDto dto) {
        return associationService.createAssociation(dto);
    }

    @Operation(summary = "Update an association")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Association updated"),
            @ApiResponse(responseCode = "400", description = "Invalid request"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Association not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public AssociationDto updateAssociation(
            @Parameter(description = "Association ID", required = true)
            @PathVariable("id") Long id,
            @Valid @RequestBody AssociationDto dto) {
        return associationService.updateAssociation(id, dto);
    }

    @Operation(summary = "Get an association by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Association found"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Association not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public AssociationDto getAssociationById(
            @Parameter(description = "Association ID", required = true)
            @PathVariable("id") Long id) {
        return associationService.getAssociationById(id);
    }

    @Operation(summary = "Delete an association")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Association deleted"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Association not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @DeleteMapping(value = "/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAssociation(
            @Parameter(description = "Association ID", required = true)
            @PathVariable("id") Long id) {
        associationService.deleteAssociation(id);
    }

    @Operation(summary = "List associations with filters")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Associations retrieved"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @PageableAsQueryParam
    public Page<AssociationDto> getAssociationsByFilters(
            @Parameter(description = "Filter by association name")
            @RequestParam(value = "name", required = false) String name,

            @Parameter(description = "Filter by city")
            @RequestParam(value = "city", required = false) String city,

            @Parameter(description = "Filter associations created from this date (ISO 8601)")
            @RequestParam(value = "dateCreationFrom", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dateCreationFrom,

            @Parameter(description = "Filter associations created up to this date (ISO 8601)")
            @RequestParam(value = "dateCreationTo", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dateCreationTo,

            @Parameter(description = "Filter by parent association ID")
            @RequestParam(value = "parentAssociationId", required = false) Long parentAssociationId,

            @Parameter(hidden = true) Pageable pageable) {

        AssociationFilter filter = AssociationFilter.builder()
                .name(name)
                .city(city)
                .parentAssociationId(parentAssociationId)
                .dateCreationFrom(dateCreationFrom)
                .dateCreationTo(dateCreationTo)
                .build();

        return associationService.getAssociationsByFilters(filter, pageable);
    }
}