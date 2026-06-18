package gestionAssociations.dto;

import gestionAssociations.entity.CotisationEntity.StatutCotisation;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MembreCotisationStatusDto {

    private Long memberId;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;

    // Contribution info — null if no contribution exists for the period
    private Long cotisationId;
    private BigDecimal montant;
    private String devise;
    private StatutCotisation statut;
    private LocalDate periodeDebut;
    private LocalDate periodeFin;
    private LocalDate dateEcheance;
    private LocalDateTime datePaiement;
    private String referencePaiement;
    private BigDecimal montantPenalite;

    // Computed fields
    private Boolean aCotise;   // true only if statut == PAYEE
    private Boolean enRetard;  // true if EN_RETARD, overdue and not PAYEE, or no contribution exists
}