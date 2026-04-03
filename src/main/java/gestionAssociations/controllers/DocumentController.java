package gestionAssociations.controllers;

import gestionAssociations.dto.DocumentDto;
import gestionAssociations.services.DocumentService;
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
@RequestMapping("/v1/documents")
@Tag(name = "Document Controller", description = "Endpoints pour gérer les documents")
@RequiredArgsConstructor
public class DocumentController {


    final DocumentService documentService;

    @Operation(summary = "Uploader un document")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Document uploadé"),
            @ApiResponse(responseCode = "400", description = "Requête invalide"),
            @ApiResponse(responseCode = "404", description = "Association ou membre non trouvé"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public DocumentDto uploadDocument(@Valid @RequestBody DocumentDto dto) {
        return documentService.uploadDocument(dto);
    }

    @Operation(summary = "Récupérer un document par ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Document trouvé"),
            @ApiResponse(responseCode = "404", description = "Document non trouvé"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public DocumentDto getDocumentById(
            @Parameter(description = "ID du document", required = true)
            @PathVariable("id") Long id) {
        return documentService.getDocumentById(id);
    }

    @Operation(summary = "Lister les documents d'une association")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste récupérée"),
            @ApiResponse(responseCode = "404", description = "Association non trouvée"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @PageableAsQueryParam
    @ResponseStatus(HttpStatus.OK)
    public Page<DocumentDto> getDocumentsByAssociation(
            @Parameter(description = "ID de l'association", required = true)
            @RequestParam(value = "associationId") Long associationId,
            @Parameter(hidden = true) Pageable pageable) {
        return documentService.getDocumentsByAssociation(associationId, pageable);
    }

    @Operation(summary = "Désactiver un document")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Document désactivé"),
            @ApiResponse(responseCode = "404", description = "Document non trouvé"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @PatchMapping(value = "/{id}/deactivate", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public DocumentDto deactivateDocument(
            @Parameter(description = "ID du document", required = true)
            @PathVariable("id") Long id) {
        return documentService.deactivateDocument(id);
    }
}
