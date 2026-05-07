package gestionAssociations.dto;

import gestionAssociations.entity.CotisationEntity.StatutCotisation;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CotisationDto {

    Long id;

    @NotNull(message = "Le montant est obligatoire")
    @Positive(message = "Le montant doit être strictement positif")
    BigDecimal montant;

    @Size(max = 10, message = "La devise ne peut pas dépasser 10 caractères")
    String devise;

    @NotNull(message = "Le statut est obligatoire")
    StatutCotisation statut;

    @NotNull(message = "La période de début est obligatoire")
    LocalDate periodeDebut;

    @NotNull(message = "La période de fin est obligatoire")
    LocalDate periodeFin;


    LocalDate dateEcheance;

    @PositiveOrZero(message = "La pénalité ne peut pas être négative")
    BigDecimal montantPenalite;

    @Size(max = 100, message = "La référence de paiement ne peut pas dépasser 100 caractères")
    String referencePaiement;

    @NotNull(message = "L'association est obligatoire")
    Long associationId;

    @NotNull(message = "Le membre est obligatoire")
    Long memberId;
}