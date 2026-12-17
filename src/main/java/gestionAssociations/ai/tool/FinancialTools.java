package gestionAssociations.ai.tool;

import gestionAssociations.dto.AssociationStatisticsDto;
import gestionAssociations.dto.FinancialSummaryDto;
import gestionAssociations.dto.ConsolidatedFinancialSummaryDto;
import gestionAssociations.services.ConsolidatedFinancialSummaryService;
import gestionAssociations.enums.Permission;
import gestionAssociations.security.SecurityUtils;
import gestionAssociations.services.StatisticsService;
import gestionAssociations.services.FinancialSummaryService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class FinancialTools {

    StatisticsService statisticsService;
    FinancialSummaryService financialSummaryService;
    ConsolidatedFinancialSummaryService consolidatedFinancialSummaryService;
    SecurityUtils securityUtils;

    @Tool(
            name = "get_association_financial_summary",
            description = """
                    Retrieves the current cumulative financial summary of the
                    authorized association, without a date filter.
                    Returns recorded gross payments, transfer fees, net payments,
                    outstanding contributions, project budgets and expenses,
                    reference currency, original currency breakdown and warnings.
                    Historical payment conversions are distinct from indicative
                    budget and outstanding contribution conversions.
                    Null totals are unavailable, not zero. Legacy paid statuses
                    are not evidence of recorded payment transactions.
                    This is not a cash balance or complete accounting statement.
                    """
    )
    public FinancialSummaryDto getAssociationFinancialSummary(
            ToolContext toolContext) {

        Long associationId = getAssociationId(toolContext);
        securityUtils.checkAssociationAdminAccess(associationId);
        securityUtils.checkPermission(
                associationId, Permission.ASSOCIATION_FINANCIAL_READ);

        return financialSummaryService.getFinancialSummary(associationId);
    }

    @Tool(
            name = "get_consolidated_financial_summary",
            description = """
                    Retrieves cumulative financial totals for the current association
                    and its authorized descendants, expressed in the current
                    association's reference currency. Each association is counted once.
                    Sections include local summaries and reporting exchange rates.
                    Scope restrictions and unavailable values are explicitly reported.
                    This is not a cash balance, complete accounting statement,
                    or a date-filtered report. Null totals mean unavailable, not zero.
                    """
    )
    public ConsolidatedFinancialSummaryDto getConsolidatedFinancialSummary(ToolContext toolContext) {
        Long associationId = getAssociationId(toolContext);
        return consolidatedFinancialSummaryService.getConsolidatedFinancialSummary(associationId);
    }

    @Tool(
            name = "get_association_financial_risks",
            description = """
                    Identifies recorded financial risk indicators
                    for the authorized association.

                    Includes members with outstanding contributions,
                    overdue members, overdue contribution amounts,
                    project budget overruns and budget utilization.

                    The payment rate represents the proportion of members
                    fully paid up according to contribution tracking,
                    not the proportion of individual contributions paid.

                    These are legacy period-based status indicators, not
                    payment ledger totals or verified remaining debts after
                    partial payments. Use the current financial summary for
                    actual recorded payments and current outstanding balances.

                    Do not infer insolvency or actual cash shortages
                    from these indicators alone.

                    Recommendations must use future deadlines and
                    distinguish observed facts from potential risks.
                    """
    )
    public FinancialRiskSummary getAssociationFinancialRisks(

            @ToolParam(description = "Start date in YYYY-MM-DD format")
            String startDate,

            @ToolParam(description = "End date in YYYY-MM-DD format")
            String endDate,

            ToolContext toolContext) {

        AssociationStatisticsDto statistics =
                loadStatistics(startDate, endDate, toolContext);

        var contributions = statistics.getContributions();
        var projects = statistics.getProjects();

        return new FinancialRiskSummary(
                statistics.getAssociationId(),
                statistics.getAssociationName(),
                statistics.getPeriodStart(),
                statistics.getPeriodEnd(),
                contributions.getEligibleMembers(),
                contributions.getUnpaidMembers(),
                contributions.getOverdueMembers(),
                contributions.getPaymentRate(),
                projects.getOverBudgetProjects(),
                contributions.getAmountsByCurrency(),
                projects.getBudgetsByCurrency()
        );
    }

    private AssociationStatisticsDto loadStatistics(
            String startDate,
            String endDate,
            ToolContext toolContext) {

        Long associationId = getAssociationId(toolContext);

        securityUtils.checkAssociationAdminAccess(associationId);

        securityUtils.checkPermission(
                associationId,
                Permission.ASSOCIATION_FINANCIAL_READ
        );

        LocalDate start = parseDate(startDate);
        LocalDate end = parseDate(endDate);

        if (end.isBefore(start)) {
            throw new IllegalArgumentException(
                    "End date must not be before start date"
            );
        }

        return statisticsService.getAssociationStatistics(
                associationId,
                start,
                end
        );
    }

    private Long getAssociationId(ToolContext toolContext) {

        if (toolContext == null
                || toolContext.getContext() == null) {

            throw new AccessDeniedException(
                    "AI tool context is required"
            );
        }

        Object associationId =
                toolContext.getContext().get("associationId");

        if (!(associationId instanceof Long id) || id <= 0) {

            throw new AccessDeniedException(
                    "A valid association context is required"
            );
        }

        return id;
    }

    private LocalDate parseDate(String value) {

        if (value == null || value.isBlank()) {

            throw new IllegalArgumentException(
                    "Date is required"
            );
        }

        try {

            return LocalDate.parse(value.trim());

        } catch (DateTimeParseException exception) {

            throw new IllegalArgumentException(
                    "Date must use the YYYY-MM-DD format",
                    exception
            );
        }
    }

    public record FinancialRiskSummary(
            Long associationId,
            String associationName,
            LocalDate periodStart,
            LocalDate periodEnd,
            long eligibleMembers,
            long unpaidMembers,
            long overdueMembers,
            java.math.BigDecimal fullyPaidMemberRate,
            long overBudgetProjects,
            List<AssociationStatisticsDto.ContributionAmountStatistics>
                    contributionAmountsByCurrency,
            List<AssociationStatisticsDto.ProjectBudgetStatistics>
                    projectBudgetsByCurrency
    ) {
    }
}