package gestionAssociations.dto;

import gestionAssociations.entity.CotisationConfigEntity.Periodicite;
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

    Long id;
    BigDecimal montantDefaut;
    Periodicite periodicite;
    Integer jourLimitePaiement;
    BigDecimal penaliteRetard;
    Integer delaiRappelJours;
    Long associationId;
}