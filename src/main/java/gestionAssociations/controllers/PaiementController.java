package gestionAssociations.controllers;

import gestionAssociations.dto.PaiementDto;
import gestionAssociations.dto.PaiementRequestDto;
import gestionAssociations.services.PaiementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/associations/{associationId}")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
@Tag(name = "Payments", description = "Multi-currency contribution payment management")
public class PaiementController {

    final PaiementService paiementService;

    @Operation(summary = "Register a contribution payment")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Payment registered"),
            @ApiResponse(responseCode = "400", description = "Invalid payment request"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Contribution not found"),
            @ApiResponse(responseCode = "409", description = "Payment conflict"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping("/paiements")
    public ResponseEntity<PaiementDto> createPaiement(
            @PathVariable Long associationId,
            @Valid @RequestBody PaiementRequestDto dto) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(paiementService.createPaiement(associationId, dto));
    }

    @Operation(summary = "Get a payment by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Payment retrieved"),
            @ApiResponse(responseCode = "400", description = "Invalid request"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Payment not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/paiements/{paiementId}")
    public ResponseEntity<PaiementDto> getPaiementById(
            @PathVariable Long associationId,
            @PathVariable Long paiementId) {

        return ResponseEntity.ok(
                paiementService.getPaiementById(
                        associationId,
                        paiementId
                )
        );
    }

    @Operation(summary = "Get all payments for an association")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Payments retrieved"),
            @ApiResponse(responseCode = "400", description = "Invalid pagination or request"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/paiements")
    public ResponseEntity<Page<PaiementDto>> getPaiements(
            @PathVariable Long associationId,
            @ParameterObject
            @PageableDefault(
                    size = 20,
                    sort = "datePaiement",
                    direction = Sort.Direction.DESC
            ) Pageable pageable) {

        return ResponseEntity.ok(
                paiementService.getPaiementsByAssociation(
                        associationId,
                        pageable
                )
        );
    }

    @Operation(summary = "Get all payments for a contribution")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Contribution payments retrieved"),
            @ApiResponse(responseCode = "400", description = "Invalid pagination or request"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/cotisations/{cotisationId}/paiements")
    public ResponseEntity<Page<PaiementDto>> getPaiementsByCotisation(
            @PathVariable Long associationId,
            @PathVariable Long cotisationId,
            @ParameterObject
            @PageableDefault(
                    size = 20,
                    sort = "datePaiement",
                    direction = Sort.Direction.DESC
            ) Pageable pageable) {

        return ResponseEntity.ok(
                paiementService.getPaiementsByCotisation(
                        associationId,
                        cotisationId,
                        pageable
                )
        );
    }
}