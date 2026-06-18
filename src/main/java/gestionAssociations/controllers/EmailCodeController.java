package gestionAssociations.controllers;

import gestionAssociations.dto.EmailCodeDto;
import gestionAssociations.services.EmailCodeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/email-codes")
@Tag(name = "EmailCode Controller", description = "Endpoints for managing email verification codes")
@RequiredArgsConstructor
public class EmailCodeController {

    final EmailCodeService emailCodeService;

    // Code generation

    @Operation(summary = "Generate a verification code for an email address")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Code generated and sent"),
            @ApiResponse(responseCode = "400", description = "Invalid email address"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping(value = "/generate", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public EmailCodeDto generateCode(
            @Parameter(description = "Recipient email address", required = true)
            @RequestParam("email") String email) {
        return emailCodeService.generateCode(email);
    }

    // Code verification

    @Operation(summary = "Verify a code for a given email address")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Code verified"),
            @ApiResponse(responseCode = "404", description = "Code not found or expired"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping(value = "/verify", produces = MediaType.APPLICATION_JSON_VALUE)
    public EmailCodeDto verifyCode(
            @Parameter(description = "Email address associated with the code", required = true)
            @RequestParam("email") String email,
            @Parameter(description = "Verification code received by email", required = true)
            @RequestParam("code") String code) {
        return emailCodeService.verifyCode(email, code);
    }

    // Cleanup

    @Operation(summary = "Delete all expired verification codes")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Expired codes deleted"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @DeleteMapping(value = "/expired")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteExpiredCodes() {
        emailCodeService.deleteExpiredCodes();
    }
}