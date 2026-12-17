package gestionAssociations.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CurrencyFinancialSummaryDto {

    private String currency;

    private BigDecimal totalOriginalPayments;

    private BigDecimal totalOutstandingContributions;

    private BigDecimal totalProjectBudget;

    private BigDecimal totalProjectExpenses;

    private BigDecimal remainingProjectBudget;

    private BigDecimal exchangeRate;

    private String exchangeRateSource;

    private LocalDateTime exchangeRateEffectiveAt;

    private boolean conversionAvailable;
}