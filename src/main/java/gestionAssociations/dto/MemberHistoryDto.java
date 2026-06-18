package gestionAssociations.dto;

import gestionAssociations.enums.StatutMembre;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MemberHistoryDto {

    // Read-only: set by the server on creation
    private Long id;

    private StatutMembre ancienStatut;

    @NotNull(message = "Le nouveau statut est obligatoire")
    private StatutMembre nouveauStatut;

    private String motif;

    // Read-only: automatically set by the server on creation
    private LocalDateTime dateChangement;

    @NotNull(message = "L'identifiant du membre est obligatoire")
    private Long memberId;

    @NotNull(message = "L'identifiant de l'association est obligatoire")
    private Long associationId;

    // Read-only: set from the security context; null if the change was automatic
    private Long modifieParId;

    // Read-only: full name of the user who triggered the change
    private String modifieParNom;
}