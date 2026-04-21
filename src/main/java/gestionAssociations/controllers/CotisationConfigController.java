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
@Tag(name = "CotisationConfig Controller", description = "Endpoints pour gérer les configurations de cotisation")
@RequiredArgsConstructor
public class CotisationConfigController {

    final CotisationConfigService cotisationConfigService;

    @Operation(summary = "Créer une configuration de cotisation")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Configuration créée"),
            @ApiResponse(responseCode = "404", description = "Association non trouvée"),
            @ApiResponse(responseCode = "400", description = "Requête invalide"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public CotisationConfigDto createConfig(
            @Valid @RequestBody CotisationConfigDto dto) {
        return cotisationConfigService.createConfig(dto);
    }

    @Operation(summary = "Mettre à jour la configuration d'une association")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Configuration mise à jour"),
            @ApiResponse(responseCode = "404", description = "Configuration non trouvée"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @PutMapping(value = "/association/{associationId}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public CotisationConfigDto updateConfig(
            @Parameter(description = "ID de l'association", required = true)
            @PathVariable("associationId") Long associationId,
            @Valid @RequestBody CotisationConfigDto dto) {
        return cotisationConfigService.updateConfig(associationId, dto);
    }

    @Operation(summary = "Récupérer la configuration d'une association")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Configuration trouvée"),
            @ApiResponse(responseCode = "404", description = "Configuration non trouvée"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @GetMapping(value = "/association/{associationId}", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public CotisationConfigDto getConfigByAssociation(
            @Parameter(description = "ID de l'association", required = true)
            @PathVariable("associationId") Long associationId) {
        return cotisationConfigService.getConfigByAssociation(associationId);
    }

    @Operation(summary = "Supprimer la configuration d'une association")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Configuration supprimée"),
            @ApiResponse(responseCode = "404", description = "Configuration non trouvée"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @DeleteMapping(value = "/association/{associationId}", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public CotisationConfigDto deleteConfig(
            @Parameter(description = "ID de l'association", required = true)
            @PathVariable("associationId") Long associationId) {
        return cotisationConfigService.deleteConfig(associationId);
    }
}