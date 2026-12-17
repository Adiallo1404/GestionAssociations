package gestionAssociations.controllers;

import gestionAssociations.dto.FinancialSummaryDto;
import gestionAssociations.dto.ConsolidatedFinancialSummaryDto;
import gestionAssociations.services.ConsolidatedFinancialSummaryService;
import gestionAssociations.services.FinancialSummaryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.http.CacheControl;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/associations/{associationId}/finances")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
@Tag(
        name = "Financial Summary",
        description = "Multi-currency financial reporting"
)
public class FinancialSummaryController {

    final FinancialSummaryService financialSummaryService;
    final ConsolidatedFinancialSummaryService consolidatedFinancialSummaryService;

    @Operation(summary = "Get the financial summary of an association")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Financial summary retrieved"),
            @ApiResponse(responseCode = "400", description = "Invalid request"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Association not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/summary")
    public ResponseEntity<FinancialSummaryDto> getFinancialSummary(
            @PathVariable Long associationId) {

        return ResponseEntity.ok(
                financialSummaryService.getFinancialSummary(
                        associationId
                )
        );
    }

    @Operation(summary = "Get the consolidated financial summary of an association",
            description = "Includes the selected association and authorized descendants in its reference currency.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Consolidated financial summary retrieved"),
            @ApiResponse(responseCode = "400", description = "Invalid request or missing reference currency"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Association not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/summary/consolidated")
    public ResponseEntity<ConsolidatedFinancialSummaryDto> getConsolidatedFinancialSummary(
            @PathVariable Long associationId) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(consolidatedFinancialSummaryService.getConsolidatedFinancialSummary(associationId));
    }
}
