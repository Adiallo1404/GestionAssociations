package gestionAssociations.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Cumulative reporting view of a selected association and its authorized descendants.
 * Monetary totals are expressed in the selected association's reference currency.
 */
public record ConsolidatedFinancialSummaryDto(
        Long associationId,
        String associationName,
        String referenceCurrency,
        LocalDateTime calculatedAt,
        boolean scopeComplete,
        boolean consolidationComplete,
        Totals totals,
        List<Section> sections,
        List<String> warnings
) {
    public record Totals(
            BigDecimal totalGrossPayments,
            BigDecimal totalTransferFees,
            BigDecimal totalNetPayments,
            BigDecimal totalOutstandingContributions,
            BigDecimal totalProjectBudget,
            BigDecimal totalProjectExpenses,
            BigDecimal remainingProjectBudget,
            BigDecimal budgetConsumptionPercentage,
            Long totalContributions,
            Long paidContributions,
            Long pendingContributions,
            Long overdueContributions,
            Long cancelledContributions,
            Long totalPayments,
            Long partiallyPaidContributions,
            Long legacyPaidContributions,
            Long totalProjects
    ) {}

    public record Section(
            Long associationId,
            String associationName,
            String referenceCurrency,
            FinancialSummaryDto localSummary,
            ExchangeRateDto reportingRate,
            Totals convertedTotals,
            boolean consolidationComplete
    ) {}
}
