package gestionAssociations.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FinancialSummaryDto {

    private Long associationId;

    private String associationName;

    private String referenceCurrency;

    private LocalDateTime calculatedAt;

    // Recorded contribution payments
    private BigDecimal totalGrossPayments;

    private BigDecimal totalTransferFees;

    private BigDecimal totalNetPayments;

    // Outstanding contributions
    private BigDecimal totalOutstandingContributions;

    // Project finances
    private BigDecimal totalProjectBudget;

    private BigDecimal totalProjectExpenses;

    private BigDecimal remainingProjectBudget;

    private BigDecimal budgetConsumptionPercentage;

    // Contribution statistics
    private long totalContributions;

    private long paidContributions;

    private long pendingContributions;

    private long overdueContributions;

    private long cancelledContributions;

    // Payment statistics
    private long totalPayments;

    private long partiallyPaidContributions;

    private long legacyPaidContributions;

    // Project statistics
    private long totalProjects;

    // Consolidation details
    private boolean consolidationComplete;

    private List<CurrencyFinancialSummaryDto> currencyBreakdown;

    private List<String> warnings;
}