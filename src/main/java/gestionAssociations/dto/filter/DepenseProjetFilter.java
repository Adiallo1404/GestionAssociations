package gestionAssociations.dto.filter;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class DepenseProjetFilter {

    private Long projetId;

    private BigDecimal montantMin;

    private BigDecimal montantMax;

    // Filter by expense date range
    private LocalDate dateDepenseFrom;

    private LocalDate dateDepenseTo;
}