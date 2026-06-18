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

    private CotisationEntity.StatutCotisation statut;

    private LocalDate periodeDebut;

    private LocalDate periodeFin;

    private LocalDate dateEcheance;

    // Filter by payment date range
    private LocalDateTime datePaiementFrom;

    private LocalDateTime datePaiementTo;

    private BigDecimal montantMin;

    private BigDecimal montantMax;

    private Long associationId;

    private Long memberId;

    // Used by SUPER_ADMIN to filter across multiple associations at once
    private Set<Long> associationIds;
}