package gestionAssociations.ai.tool;

import gestionAssociations.dto.AssociationStatisticsDto;
import gestionAssociations.enums.Permission;
import gestionAssociations.security.SecurityUtils;
import gestionAssociations.services.StatisticsService;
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
    SecurityUtils securityUtils;

    @Tool(
            name = "get_association_financial_summary",
            description = """
                    Retrieves the financial summary of the authorized association.

                    Includes expected contributions, collected contributions,
                    outstanding amounts, overdue amounts, project budgets,
                    cumulative project expenses and remaining project budgets.

                    All monetary amounts are grouped by currency.
                    Never add amounts from different currencies.

                    This is a partial financial report, not a complete
                    accounting statement or actual cash balance.

                    Contribution amounts exclude penalties.
                    Project expenses are cumulative, not period-specific.
                    """
    )
    public FinancialSummary getAssociationFinancialSummary(

            @ToolParam(description = "Start date in YYYY-MM-DD format")
            String startDate,

            @ToolParam(description = "End date in YYYY-MM-DD format")
            String endDate,

            ToolContext toolContext) {

        AssociationStatisticsDto statistics =
                loadStatistics(startDate, endDate, toolContext);

        return new FinancialSummary(
                statistics.getAssociationId(),
                statistics.getAssociationName(),
                statistics.getPeriodStart(),
                statistics.getPeriodEnd(),
                statistics.getContributions().getAmountsByCurrency(),
                statistics.getProjects().getBudgetsByCurrency(),
                statistics.getProjects().getOverBudgetProjects()
        );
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

    public record FinancialSummary(
            Long associationId,
            String associationName,
            LocalDate periodStart,
            LocalDate periodEnd,
            List<AssociationStatisticsDto.ContributionAmountStatistics>
                    contributionAmountsByCurrency,
            List<AssociationStatisticsDto.ProjectBudgetStatistics>
                    projectBudgetsByCurrency,
            long overBudgetProjects
    ) {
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