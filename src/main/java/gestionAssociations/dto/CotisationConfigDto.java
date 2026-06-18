package gestionAssociations.dto;

import gestionAssociations.entity.CotisationConfigEntity.Periodicite;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CotisationConfigDto {

    private Long id;

    @NotNull(message = "Default amount is required")
    @DecimalMin("0.00")
    private BigDecimal montantDefaut;

    private Periodicite periodicite;

    @Min(1) @Max(31)
    private Integer jourLimitePaiement;

    @DecimalMin("0.00")
    private BigDecimal penaliteRetard;

    private Integer delaiRappelJours;

    @NotNull(message = "Association ID is required")
    private Long associationId;
}