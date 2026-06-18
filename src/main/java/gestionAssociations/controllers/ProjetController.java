package gestionAssociations.controllers;

import gestionAssociations.dto.DepenseProjetDto;
import gestionAssociations.dto.PartenaireProjetDto;
import gestionAssociations.dto.ProjetDto;
import gestionAssociations.dto.filter.ProjetFilter;
import gestionAssociations.enums.StatutProjet;
import gestionAssociations.services.ProjetService;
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

import java.util.List;

@RestController
@RequestMapping("/v1/projets")
@Tag(name = "Projet", description = "Endpoints for managing projects, expenses and partners")
@RequiredArgsConstructor
public class ProjetController {

    private final ProjetService projetService;

    @Operation(summary = "Create a project")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Project created"),
            @ApiResponse(responseCode = "400", description = "Invalid request body"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public ProjetDto createProjet(@Valid @RequestBody ProjetDto dto) {
        return projetService.createProjet(dto);
    }

    @Operation(summary = "Update a project")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Project updated"),
            @ApiResponse(responseCode = "400", description = "Invalid request body"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Project not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ProjetDto updateProjet(
            @Parameter(description = "Project ID", required = true)
            @PathVariable("id") Long id,
            @Valid @RequestBody ProjetDto dto) {
        return projetService.updateProjet(id, dto);
    }

    @Operation(summary = "Get a project by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Project found"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Project not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ProjetDto getProjetById(
            @Parameter(description = "Project ID", required = true)
            @PathVariable("id") Long id) {
        return projetService.getProjetById(id);
    }

    @Operation(summary = "Delete a project")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Project deleted"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Project not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @DeleteMapping(value = "/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProjet(
            @Parameter(description = "Project ID", required = true)
            @PathVariable("id") Long id) {
        projetService.deleteProjet(id);
    }

    @Operation(summary = "List projects with filters")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "List retrieved"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @PageableAsQueryParam
    public Page<ProjetDto> getProjetsByFilters(
            @Parameter(description = "Project name") @RequestParam(required = false) String nom,
            @Parameter(description = "Project status") @RequestParam(required = false) StatutProjet statut,
            @Parameter(description = "Association ID") @RequestParam(required = false) Long associationId,
            @Parameter(description = "Project manager ID") @RequestParam(required = false) Long chefDeProjetId,
            @Parameter(hidden = true) Pageable pageable) {

        ProjetFilter filter = ProjetFilter.builder()
                .nom(nom)
                .statut(statut)
                .associationId(associationId)
                .chefDeProjetId(chefDeProjetId)
                .build();

        return projetService.getProjetsByFilters(filter, pageable);
    }

    @Operation(summary = "Add an expense to a project")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Expense added"),
            @ApiResponse(responseCode = "400", description = "Invalid request body"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Project not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping(value = "/{projetId}/depenses", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public DepenseProjetDto addDepense(
            @Parameter(description = "Project ID", required = true)
            @PathVariable("projetId") Long projetId,
            @Valid @RequestBody DepenseProjetDto dto) {
        return projetService.addDepense(projetId, dto);
    }

    @Operation(summary = "Update an expense")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Expense updated"),
            @ApiResponse(responseCode = "400", description = "Invalid request body"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Expense not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PutMapping(value = "/depenses/{depenseId}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public DepenseProjetDto updateDepense(
            @Parameter(description = "Expense ID", required = true)
            @PathVariable("depenseId") Long depenseId,
            @Valid @RequestBody DepenseProjetDto dto) {
        return projetService.updateDepense(depenseId, dto);
    }

    @Operation(summary = "Delete an expense")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Expense deleted"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Expense not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @DeleteMapping(value = "/depenses/{depenseId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteDepense(
            @Parameter(description = "Expense ID", required = true)
            @PathVariable("depenseId") Long depenseId) {
        projetService.deleteDepense(depenseId);
    }

    @Operation(summary = "List expenses for a project")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "List retrieved"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Project not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping(value = "/{projetId}/depenses", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<DepenseProjetDto> getDepenses(
            @Parameter(description = "Project ID", required = true)
            @PathVariable("projetId") Long projetId) {
        return projetService.getDepensesByProjet(projetId);
    }

    @Operation(summary = "Add a partner to a project")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Partner added"),
            @ApiResponse(responseCode = "400", description = "Invalid request body"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Project not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping(value = "/{projetId}/partenaires", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public PartenaireProjetDto addPartenaire(
            @Parameter(description = "Project ID", required = true)
            @PathVariable("projetId") Long projetId,
            @Valid @RequestBody PartenaireProjetDto dto) {
        return projetService.addPartenaire(projetId, dto);
    }

    @Operation(summary = "Update a partner")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Partner updated"),
            @ApiResponse(responseCode = "400", description = "Invalid request body"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Partner not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PutMapping(value = "/partenaires/{partenaireId}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public PartenaireProjetDto updatePartenaire(
            @Parameter(description = "Partner ID", required = true)
            @PathVariable("partenaireId") Long partenaireId,
            @Valid @RequestBody PartenaireProjetDto dto) {
        return projetService.updatePartenaire(partenaireId, dto);
    }

    @Operation(summary = "Delete a partner")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Partner deleted"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Partner not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @DeleteMapping(value = "/partenaires/{partenaireId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePartenaire(
            @Parameter(description = "Partner ID", required = true)
            @PathVariable("partenaireId") Long partenaireId) {
        projetService.deletePartenaire(partenaireId);
    }

    @Operation(summary = "List partners for a project")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "List retrieved"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Project not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping(value = "/{projetId}/partenaires", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<PartenaireProjetDto> getPartenaires(
            @Parameter(description = "Project ID", required = true)
            @PathVariable("projetId") Long projetId) {
        return projetService.getPartenairesByProjet(projetId);
    }
}