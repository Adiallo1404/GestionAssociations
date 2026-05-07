package gestionAssociations.dto.filter;


import gestionAssociations.entity.CotisationEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CotisationFilter {

    CotisationEntity.StatutCotisation statut;

    LocalDate periodeDebut;

    LocalDate periodeFin;

    LocalDate dateEcheance;

    LocalDateTime datePaiement;

    BigDecimal montantMin;

    BigDecimal montantMax;

    Long associationId;

    Long memberId;

    Set<Long> associationIds;
}
