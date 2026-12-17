package gestionAssociations.services;

import gestionAssociations.dto.ConsolidatedFinancialSummaryDto;

public interface ConsolidatedFinancialSummaryService {

    ConsolidatedFinancialSummaryDto getConsolidatedFinancialSummary(Long associationId);
}
