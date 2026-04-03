package gestionAssociations.controllers;


import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import gestionAssociations.dto.MemberDto;
import gestionAssociations.dto.filter.MemberFilter;
import gestionAssociations.services.MemberService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import org.springdoc.core.converters.models.PageableAsQueryParam;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/v1/members")
@Tag(name = "Member Controller", description = "Endpoints pour gérer les membres")
@RequiredArgsConstructor
public class MemberController {

    final MemberService memberService;

    @Operation(summary = "Créer un membre")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Membre créé"),
            @ApiResponse(responseCode = "400", description = "Requête invalide"),
            @ApiResponse(responseCode = "409", description = "Email déjà existant"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public MemberDto createMember(@Valid @RequestBody MemberDto dto) {
        return memberService.createMember(dto);
    }

    @Operation(summary = "Mettre à jour un membre")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Membre mis à jour"),
            @ApiResponse(responseCode = "400", description = "Requête invalide"),
            @ApiResponse(responseCode = "404", description = "Membre non trouvé"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public MemberDto updateMember(
            @Parameter(description = "ID du membre", required = true)
            @PathVariable("id") Long id,
            @Valid @RequestBody MemberDto dto) {
        return memberService.updateMember(id, dto);
    }

    @Operation(summary = "Récupérer un membre par ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Membre trouvé"),
            @ApiResponse(responseCode = "404", description = "Membre non trouvé"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public MemberDto getMemberById(
            @Parameter(description = "ID du membre", required = true)
            @PathVariable("id") Long id) {
        return memberService.getMemberById(id);
    }

    @Operation(summary = "Supprimer un membre")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Membre supprimé"),
            @ApiResponse(responseCode = "404", description = "Membre non trouvé"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @DeleteMapping(value = "/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMember(
            @Parameter(description = "ID du membre", required = true)
            @PathVariable("id") Long id) {
        memberService.deleteMember(id);
    }

    @Operation(summary = "Lister les membres avec filtres")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste récupérée"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @PageableAsQueryParam
    @ResponseStatus(HttpStatus.OK)
    public Page<MemberDto> getMembersByFilters(
            @Parameter(description = "Prénom") @RequestParam(value = "firstName", required = false) String firstName,
            @Parameter(description = "Nom") @RequestParam(value = "lastName", required = false) String lastName,
            @Parameter(description = "Email") @RequestParam(value = "email", required = false) String email,
            @Parameter(description = "Téléphone") @RequestParam(value = "phone", required = false) String phone,
            @Parameter(description = "Actif") @RequestParam(value = "active", required = false) Boolean active,
            @Parameter(description = "ID de l'association") @RequestParam(value = "associationId", required = false) Long associationId,
            @Parameter(description = "Date d'adhésion (format: yyyy-MM-dd'T'HH:mm:ss)")
            @RequestParam(value = "membershipDate", required = false)
            @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss") LocalDateTime membershipDate,
            @Parameter(hidden = true) Pageable pageable) {

        MemberFilter filter = MemberFilter.builder()
                .firstName(firstName)
                .lastName(lastName)
                .email(email)
                .phone(phone)
                .active(active)
                .associationId(associationId)
                .membershipDate(membershipDate)
                .build();

        return memberService.getMembersByFilters(filter, pageable);
    }
}
