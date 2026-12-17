package gestionAssociations.controllers;

import gestionAssociations.services.FinancialReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.CacheControl;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/v1/associations/{associationId}/finances/reports")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
@Tag(name = "Financial Reports", description = "Multicurrency financial report management")
public class FinancialReportController {

    final FinancialReportService financialReportService;

    static final String EXCEL_MEDIA_TYPE =
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";

    @Operation(summary = "Download financial PDF report")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "PDF report generated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request or financial configuration"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Association not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping(value = "/pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> downloadPdf(
            @PathVariable Long associationId) {

        byte[] report = financialReportService.generatePdf(associationId);

        return buildResponse(
                report,
                buildFilename(associationId, "pdf"),
                MediaType.APPLICATION_PDF
        );
    }

    @Operation(summary = "Download financial Excel report")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Excel report generated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request or financial configuration"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Association not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping(value = "/excel", produces = EXCEL_MEDIA_TYPE)
    public ResponseEntity<byte[]> downloadExcel(
            @PathVariable Long associationId) {

        byte[] report = financialReportService.generateExcel(associationId);

        return buildResponse(
                report,
                buildFilename(associationId, "xlsx"),
                MediaType.parseMediaType(EXCEL_MEDIA_TYPE)
        );
    }

    // Builds the financial report filename.
    private String buildFilename(Long associationId, String extension) {

        return "POTTAL_AI_Finances_"
                + associationId
                + "_"
                + LocalDate.now()
                + "."
                + extension;
    }

    // Builds a secure downloadable file response.
    private ResponseEntity<byte[]> buildResponse(
            byte[] content,
            String filename,
            MediaType mediaType) {

        ContentDisposition disposition = ContentDisposition.attachment()
                .filename(filename)
                .build();

        return ResponseEntity.ok()
                .contentType(mediaType)
                .contentLength(content.length)
                .cacheControl(CacheControl.noStore())
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .body(content);
    }
}