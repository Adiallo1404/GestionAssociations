package gestionAssociations.controllers;

import gestionAssociations.dto.CotisationConfigDto;
import gestionAssociations.services.CotisationConfigService;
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

@RestController
@RequestMapping("/v1/cotisation-configs")
@Tag(name = "CotisationConfig", description = "Endpoints for managing cotisation configurations")
@RequiredArgsConstructor
public class CotisationConfigController {

    private final CotisationConfigService cotisationConfigService;

    @Operation(summary = "Create a cotisation configuration")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Configuration created"),
            @ApiResponse(responseCode = "400", description = "Invalid request body"),
            @ApiResponse(responseCode = "404", description = "Association not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public CotisationConfigDto createConfig(
            @Valid @RequestBody CotisationConfigDto dto) {
        return cotisationConfigService.createConfig(dto);
    }

    @Operation(summary = "Update the configuration of an association")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Configuration updated"),
            @ApiResponse(responseCode = "404", description = "Configuration not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PutMapping(value = "/association/{associationId}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public CotisationConfigDto updateConfig(
            @Parameter(description = "Association ID", required = true)
            @PathVariable("associationId") Long associationId,
            @Valid @RequestBody CotisationConfigDto dto) {
        return cotisationConfigService.updateConfig(associationId, dto);
    }

    @Operation(summary = "Get the configuration of an association")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Configuration found"),
            @ApiResponse(responseCode = "404", description = "Configuration not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping(value = "/association/{associationId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public CotisationConfigDto getConfigByAssociation(
            @Parameter(description = "Association ID", required = true)
            @PathVariable("associationId") Long associationId) {
        return cotisationConfigService.getConfigByAssociation(associationId);
    }

    @Operation(summary = "Delete the configuration of an association")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Configuration deleted"),
            @ApiResponse(responseCode = "404", description = "Configuration not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @DeleteMapping("/association/{associationId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteConfig(
            @Parameter(description = "Association ID", required = true)
            @PathVariable("associationId") Long associationId) {
        cotisationConfigService.deleteConfig(associationId);
    }
}