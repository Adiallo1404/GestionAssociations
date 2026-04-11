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
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.MalformedURLException;
import java.nio.file.Path;
import java.nio.file.Paths;

@RestController
@RequestMapping("/v1/documents")
@Tag(name = "Document Controller", description = "Endpoints pour gérer les documents")
@RequiredArgsConstructor
public class DocumentController {

    final DocumentService documentService;

    @Value("${app.upload.dir:uploads}")
    String uploadDir;

    @Operation(summary = "Uploader un document (métadonnées uniquement)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Document uploadé"),
            @ApiResponse(responseCode = "400", description = "Requête invalide"),
            @ApiResponse(responseCode = "404", description = "Association ou membre non trouvé"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public DocumentDto uploadDocument(@Valid @RequestBody DocumentDto dto) {
        return documentService.uploadDocument(dto);
    }

    @Operation(summary = "Uploader un fichier réel depuis le PC")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Fichier uploadé"),
            @ApiResponse(responseCode = "400", description = "Fichier manquant ou invalide"),
            @ApiResponse(responseCode = "404", description = "Association non trouvée"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @PostMapping(value = "/upload-file", consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public DocumentDto uploadFile(
            @Parameter(description = "Fichier à uploader", required = true)
            @RequestParam("file") MultipartFile file,
            @Parameter(description = "ID de l'association", required = true)
            @RequestParam("associationId") Long associationId,
            @Parameter(description = "Type de document")
            @RequestParam(value = "typeDocument", required = false) String typeDocument,
            @Parameter(description = "ID de l'utilisateur uploadeur")
            @RequestParam(value = "uploadeParId", required = false) Long uploadeParId,
            @Parameter(description = "ID du membre concerné")
            @RequestParam(value = "memberId", required = false) Long memberId) {
        return documentService.uploadFile(file, associationId, typeDocument, uploadeParId, memberId);
    }

    @Operation(summary = "Télécharger un fichier par son nom")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Fichier téléchargé"),
            @ApiResponse(responseCode = "404", description = "Fichier non trouvé"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @GetMapping("/download/{nomFichier}")
    public ResponseEntity<Resource> downloadFile(
            @Parameter(description = "Nom du fichier", required = true)
            @PathVariable String nomFichier) {
        try {
            Path filePath = Paths.get(uploadDir).resolve(nomFichier).normalize();
            Resource resource = new UrlResource(filePath.toUri());

            if (!resource.exists()) {
                return ResponseEntity.notFound().build();
            }

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + nomFichier + "\"")
                    .body(resource);

        } catch (MalformedURLException e) {
            return ResponseEntity.badRequest().build();
        }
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