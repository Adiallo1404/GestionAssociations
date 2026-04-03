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
@Tag(name = "Association Controller", description = "Endpoints pour gérer les associations")
@RequiredArgsConstructor
public class AssociationController {


    final AssociationService associationService;

    @Operation(summary = "Créer une association")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Association créée"),
            @ApiResponse(responseCode = "400", description = "Requête invalide"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public AssociationDto createAssociation(@Valid @RequestBody AssociationDto dto) {
        return associationService.createAssociation(dto);
    }

    @Operation(summary = "Mettre à jour une association")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Association mise à jour"),
            @ApiResponse(responseCode = "404", description = "Association non trouvée"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public AssociationDto updateAssociation(
            @Parameter(description = "ID de l'association", required = true)
            @PathVariable("id") Long id,
            @Valid @RequestBody AssociationDto dto) {
        return associationService.updateAssociation(id, dto);
    }

    @Operation(summary = "Récupérer une association par ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Association trouvée"),
            @ApiResponse(responseCode = "404", description = "Association non trouvée"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public AssociationDto getAssociationById(
            @Parameter(description = "ID de l'association", required = true)
            @PathVariable("id") Long id) {
        return associationService.getAssociationById(id);
    }

    @Operation(summary = "Supprimer une association")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Association supprimée"),
            @ApiResponse(responseCode = "404", description = "Association non trouvée"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @DeleteMapping(value = "/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAssociation(
            @Parameter(description = "ID de l'association", required = true)
            @PathVariable("id") Long id) {
        associationService.deleteAssociation(id);
    }

    @Operation(summary = "Lister les associations avec filtres")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste récupérée"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @PageableAsQueryParam
    @ResponseStatus(HttpStatus.OK)
    public Page<AssociationDto> getAssociationsByFilters(
            @Parameter(description = "Nom de l'association")
            @RequestParam(value = "name", required = false) String name,
            @Parameter(description = "Ville de l'association")
            @RequestParam(value = "city", required = false) String city,
            @Parameter(description = "Date de création (format: yyyy-MM-dd'T'HH:mm:ss)")
            @RequestParam(value = "dateCreation", required = false)
            @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss") LocalDateTime dateCreation,
            @Parameter(hidden = true) Pageable pageable) {

        AssociationFilter filter = AssociationFilter.builder()
                .name(name)
                .city(city)
                .dateCreation(dateCreation)
                .build();

        return associationService.getAssociationsByFilters(filter, pageable);
    }
}
