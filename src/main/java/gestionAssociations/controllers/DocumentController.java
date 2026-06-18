package gestionAssociations.controllers;

import gestionAssociations.dto.DocumentDto;
import gestionAssociations.services.DocumentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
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
@Tag(name = "Document", description = "Endpoints for managing documents")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DocumentController {

    DocumentService documentService;

    @Value("${app.upload.dir:uploads}")
    @lombok.experimental.NonFinal
    String uploadDir;

    @Operation(summary = "Upload document metadata only")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Document created"),
            @ApiResponse(responseCode = "400", description = "Invalid request"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Association or member not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping(
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    @ResponseStatus(HttpStatus.CREATED)
    public DocumentDto uploadDocument(@Valid @RequestBody DocumentDto dto) {
        return documentService.uploadDocument(dto);
    }

    @Operation(summary = "Upload a physical file with its metadata")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "File uploaded"),
            @ApiResponse(responseCode = "400", description = "Missing or invalid file"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Association not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping(
            value = "/upload-file",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    @ResponseStatus(HttpStatus.CREATED)
    public DocumentDto uploadFile(
            @Parameter(description = "File to upload", required = true)
            @RequestPart("file") MultipartFile file,

            @Parameter(description = "Document metadata: associationId, typeDocument, memberId")
            @RequestPart("metadata") DocumentDto dto) {

        return documentService.uploadFile(file, dto);
    }

    @Operation(summary = "Download a file by its name")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "File downloaded"),
            @ApiResponse(responseCode = "400", description = "Malformed or invalid file path"),
            @ApiResponse(responseCode = "404", description = "File not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/download/{nomFichier}")
    public ResponseEntity<Resource> downloadFile(
            @Parameter(description = "File name", required = true)
            @PathVariable String nomFichier) {

        try {
            Path baseDir = Paths.get(uploadDir).toAbsolutePath().normalize();
            Path filePath = baseDir.resolve(nomFichier).normalize();

            if (!filePath.startsWith(baseDir)) {
                return ResponseEntity.badRequest().build();
            }

            Resource resource = new UrlResource(filePath.toUri());

            if (!resource.exists() || !resource.isReadable()) {
                return ResponseEntity.notFound().build();
            }

            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .header(
                            HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=\"" + nomFichier + "\""
                    )
                    .body(resource);

        } catch (MalformedURLException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @Operation(summary = "Get a document by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Document found"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Document not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public DocumentDto getDocumentById(
            @Parameter(description = "Document ID", required = true)
            @PathVariable("id") Long id) {
        return documentService.getDocumentById(id);
    }

    @Operation(summary = "List documents for a given association")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Documents retrieved"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Association not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @PageableAsQueryParam
    public Page<DocumentDto> getDocumentsByAssociation(
            @Parameter(description = "Association ID", required = true)
            @RequestParam Long associationId,
            @Parameter(hidden = true) Pageable pageable) {
        return documentService.getDocumentsByAssociation(associationId, pageable);
    }

    @Operation(summary = "Deactivate a document")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Document deactivated"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Document not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PatchMapping(value = "/{id}/deactivate")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivateDocument(
            @Parameter(description = "Document ID", required = true)
            @PathVariable("id") Long id) {
        documentService.deactivateDocument(id);
    }

    @Operation(summary = "Permanently delete a document")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Document deleted"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Document not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @DeleteMapping(value = "/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteDocument(
            @Parameter(description = "Document ID", required = true)
            @PathVariable("id") Long id) {
        documentService.deleteDocument(id);
    }
}