package gestionAssociations.controllers;

import gestionAssociations.dto.ExchangeRateDto;
import gestionAssociations.services.ExchangeRateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/v1/exchange-rates")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Tag(name = "Exchange Rates", description = "Exchange rate management")
public class ExchangeRateController {

    final ExchangeRateService exchangeRateService;

    @Operation(summary = "Create an exchange rate")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Exchange rate created"),
            @ApiResponse(responseCode = "400", description = "Invalid request"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ExchangeRateDto> createExchangeRate(
            @Valid @RequestBody ExchangeRateDto dto) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(exchangeRateService.createExchangeRate(dto));
    }

    @Operation(summary = "Get an exchange rate by currency pair and date")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Exchange rate retrieved"),
            @ApiResponse(responseCode = "400", description = "Invalid currency or date"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "404", description = "Exchange rate not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ExchangeRateDto> getExchangeRate(
            @RequestParam String sourceCurrency,
            @RequestParam String targetCurrency,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime effectiveAt) {

        LocalDateTime referenceDate = effectiveAt == null
                ? LocalDateTime.now()
                : effectiveAt;

        return ResponseEntity.ok(
                exchangeRateService.getExchangeRate(
                        sourceCurrency,
                        targetCurrency,
                        referenceDate
                )
        );
    }
}