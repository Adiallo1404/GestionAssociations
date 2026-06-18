package gestionAssociations.controllers;

import gestionAssociations.dto.CotisationDto;
import gestionAssociations.dto.MembreCotisationStatusDto;
import gestionAssociations.dto.filter.CotisationFilter;
import gestionAssociations.entity.CotisationEntity.StatutCotisation;
import gestionAssociations.services.CotisationService;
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

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/v1/cotisations")
@Tag(name = "Cotisation", description = "Endpoints for managing member contributions")
@RequiredArgsConstructor
public class CotisationController {

    private final CotisationService cotisationService;

    @Operation(summary = "Create a contribution", description = "Creates a new contribution for a member")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Contribution created"),
            @ApiResponse(responseCode = "400", description = "Invalid request body"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public CotisationDto createCotisation(@Valid @RequestBody CotisationDto dto) {
        return cotisationService.createCotisation(dto);
    }

    @Operation(summary = "Update a contribution", description = "Updates an existing contribution by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Contribution updated"),
            @ApiResponse(responseCode = "400", description = "Invalid request body"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Contribution not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public CotisationDto updateCotisation(
            @Parameter(description = "Contribution ID", required = true)
            @PathVariable("id") Long id,
            @Valid @RequestBody CotisationDto dto) {
        return cotisationService.updateCotisation(id, dto);
    }

    @Operation(summary = "Get a contribution by ID", description = "Returns the details of a contribution")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Contribution found"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Contribution not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public CotisationDto getCotisationById(
            @Parameter(description = "Contribution ID", required = true)
            @PathVariable("id") Long id) {
        return cotisationService.getCotisationById(id);
    }

    @Operation(summary = "Delete a contribution", description = "Deletes a contribution by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Contribution deleted"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Contribution not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @DeleteMapping(value = "/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCotisation(
            @Parameter(description = "Contribution ID", required = true)
            @PathVariable("id") Long id) {
        cotisationService.deleteCotisation(id);
    }

    @Operation(summary = "List contributions with filters", description = "Returns a paginated list of contributions matching the given criteria")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "List retrieved"),
            @ApiResponse(responseCode = "400", description = "Invalid parameters"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @PageableAsQueryParam
    public Page<CotisationDto> getCotisationsByFilters(
            @Parameter(description = "Contribution status") @RequestParam(required = false) StatutCotisation statut,
            @Parameter(description = "Period start date") @RequestParam(required = false) LocalDate periodeDebut,
            @Parameter(description = "Period end date") @RequestParam(required = false) LocalDate periodeFin,
            @Parameter(description = "Due date") @RequestParam(required = false) LocalDate dateEcheance,
            @Parameter(description = "Payment date from") @RequestParam(required = false) LocalDateTime datePaiementFrom,
            @Parameter(description = "Payment date to") @RequestParam(required = false) LocalDateTime datePaiementTo,
            @Parameter(description = "Minimum amount") @RequestParam(required = false) BigDecimal montantMin,
            @Parameter(description = "Maximum amount") @RequestParam(required = false) BigDecimal montantMax,
            @Parameter(description = "Association ID") @RequestParam(required = false) Long associationId,
            @Parameter(description = "Member ID") @RequestParam(required = false) Long memberId,
            @Parameter(hidden = true) Pageable pageable) {

        CotisationFilter filter = CotisationFilter.builder()
                .statut(statut)
                .periodeDebut(periodeDebut)
                .periodeFin(periodeFin)
                .dateEcheance(dateEcheance)
                .datePaiementFrom(datePaiementFrom)
                .datePaiementTo(datePaiementTo)
                .montantMin(montantMin)
                .montantMax(montantMax)
                .associationId(associationId)
                .memberId(memberId)
                .build();

        return cotisationService.getCotisationsByFilters(filter, pageable);
    }

    @Operation(
            summary = "Contribution tracking per member",
            description = "ADMIN/SUPER_ADMIN only — returns all members with their contribution status for a given period"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Tracking data retrieved"),
            @ApiResponse(responseCode = "400", description = "Invalid parameters"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping(value = "/suivi", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<MembreCotisationStatusDto> getSuiviCotisations(
            @Parameter(description = "Association ID", required = true) @RequestParam Long associationId,
            @Parameter(description = "Period start date", required = true) @RequestParam LocalDate debut,
            @Parameter(description = "Period end date", required = true) @RequestParam LocalDate fin) {
        return cotisationService.getSuiviCotisationsParAssociation(associationId, debut, fin);
    }

    @Operation(
            summary = "Non-contributing members",
            description = "ADMIN/SUPER_ADMIN only — returns members with no PAID contribution for the given period"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "List retrieved"),
            @ApiResponse(responseCode = "400", description = "Invalid parameters"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping(value = "/non-cotisants", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<MembreCotisationStatusDto> getMembresNonCotisants(
            @Parameter(description = "Association ID", required = true) @RequestParam Long associationId,
            @Parameter(description = "Period start date", required = true) @RequestParam LocalDate debut,
            @Parameter(description = "Period end date", required = true) @RequestParam LocalDate fin) {
        return cotisationService.getMembresNonCotisants(associationId, debut, fin);
    }
}