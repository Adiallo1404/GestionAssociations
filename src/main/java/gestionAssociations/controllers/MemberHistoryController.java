package gestionAssociations.controllers;

import gestionAssociations.dto.MemberHistoryDto;
import gestionAssociations.dto.filter.MemberHistoryFilter;
import gestionAssociations.enums.StatutMembre;
import gestionAssociations.services.MemberHistoryService;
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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/member-histories")
@Tag(name = "MemberHistory", description = "Endpoints for managing member status history")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MemberHistoryController {

    MemberHistoryService memberHistoryService;

    @Operation(summary = "Create a member history entry")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "History entry created"),
            @ApiResponse(responseCode = "400", description = "Invalid request body"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Member or association not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public MemberHistoryDto createHistory(@Valid @RequestBody MemberHistoryDto dto) {
        return memberHistoryService.createHistory(dto);
    }

    @Operation(summary = "Get a history entry by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "History entry found"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "History entry not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public MemberHistoryDto getHistoryById(
            @Parameter(description = "History entry ID", required = true)
            @PathVariable("id") Long id) {
        return memberHistoryService.getHistoryById(id);
    }

    @Operation(summary = "List history entries with filters")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "List retrieved"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @PageableAsQueryParam
    public Page<MemberHistoryDto> getHistoriesByFilters(
            @Parameter(description = "Filter by member ID")
            @RequestParam(required = false) Long memberId,
            @Parameter(description = "Filter by association ID")
            @RequestParam(required = false) Long associationId,
            @Parameter(description = "Filter by new status (ACTIF, INACTIF, ANCIEN, SUSPENDU)")
            @RequestParam(required = false) StatutMembre nouveauStatut,
            @Parameter(description = "Filter by modifier user ID")
            @RequestParam(required = false) Long modifieParId,
            @Parameter(hidden = true) Pageable pageable) {

        MemberHistoryFilter filter = MemberHistoryFilter.builder()
                .memberId(memberId)
                .associationId(associationId)
                .nouveauStatut(nouveauStatut)
                .modifieParId(modifieParId)
                .build();

        return memberHistoryService.getHistoriesByFilters(filter, pageable);
    }

    @Operation(summary = "Delete a history entry by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "History entry deleted"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "History entry not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @DeleteMapping(value = "/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteHistory(
            @Parameter(description = "History entry ID", required = true)
            @PathVariable("id") Long id) {
        memberHistoryService.deleteHistory(id);
    }
}