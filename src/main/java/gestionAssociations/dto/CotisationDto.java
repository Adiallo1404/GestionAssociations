package gestionAssociations.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import gestionAssociations.entity.CotisationEntity.StatutCotisation;
import jakarta.validation.constraints.*;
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
public class CotisationDto {

    private Long id;

    @NotNull(message = "Amount is required")
    @Positive(message = "Amount must be strictly positive")
    private BigDecimal montant;

    @Size(max = 10, message = "Currency must not exceed 10 characters")
    private String devise;

    @NotNull(message = "Status is required")
    private StatutCotisation statut;

    @NotNull(message = "Start period is required")
    private LocalDate periodeDebut;

    @NotNull(message = "End period is required")
    private LocalDate periodeFin;

    private LocalDate dateEcheance;

    // Set automatically when the contribution is paid — not writable by the client
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private LocalDateTime datePaiement;

    @PositiveOrZero(message = "Penalty amount must be zero or positive")
    private BigDecimal montantPenalite;

    @Size(max = 100, message = "Payment reference must not exceed 100 characters")
    private String referencePaiement;

    @NotNull(message = "Association is required")
    private Long associationId;

    @NotNull(message = "Member is required")
    private Long memberId;

    // Set automatically by the server on creation — not writable by the client
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private LocalDateTime dateCreation;

    // Validates that periodeFin is strictly after periodeDebut
    @AssertTrue(message = "End period must be after start period")
    private boolean isPeriodeValide() {
        return periodeDebut == null || periodeFin == null || periodeFin.isAfter(periodeDebut);
    }
}