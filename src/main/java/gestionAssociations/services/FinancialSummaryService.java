package gestionAssociations.services;

import gestionAssociations.dto.FinancialSummaryDto;

public interface FinancialSummaryService {

    FinancialSummaryDto getFinancialSummary(Long associationId);
}