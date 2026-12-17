package gestionAssociations.ai.tool;

import gestionAssociations.dto.AssociationStatisticsDto;
import gestionAssociations.dto.PersonalStatisticsDto;
import gestionAssociations.dto.PlatformStatisticsDto;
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

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class StatisticsTools {

    StatisticsService statisticsService;
    SecurityUtils securityUtils;

    @Tool(
            name = "get_association_statistics",
            description = """
                    Retrieves comprehensive statistics for the authorized
                    association over a specified period.

                    Includes current membership statistics, new members,
                    contribution payment rates, unpaid and overdue members,
                    financial amounts grouped by currency, project statuses,
                    budget utilization and monthly member status changes.

                    Contribution and project periods are selected by overlap.
                    Project budgets and expenses are cumulative amounts.
                    Current statuses are not historical snapshots.
                    Contribution amounts exclude penalties.
                    Status-based amounts are not payment ledger totals and
                    may not account for partial payments. Use the financial
                    summary tool for current consolidated financial amounts.

                    Use this tool for association reports, performance
                    analysis and evidence-based recommendations.
                    Restricted to authorized association admins and super admins.
                    """
    )
    public AssociationStatisticsDto getAssociationStatistics(

            @ToolParam(
                    description = "Analysis start date in YYYY-MM-DD format"
            )
            String startDate,

            @ToolParam(
                    description = "Analysis end date in YYYY-MM-DD format"
            )
            String endDate,

            ToolContext toolContext) {

        Long associationId = getAssociationId(toolContext);

        securityUtils.checkAssociationAdminAccess(associationId);

        securityUtils.checkPermission(
                associationId,
                Permission.ASSOCIATION_STATISTICS_READ
        );

        securityUtils.checkPermission(
                associationId,
                Permission.ASSOCIATION_FINANCIAL_READ
        );

        DateRange period = parsePeriod(startDate, endDate);

        return statisticsService.getAssociationStatistics(
                associationId,
                period.startDate(),
                period.endDate()
        );
    }

    @Tool(
            name = "get_personal_statistics",
            description = """
                    Retrieves personal statistics for the authenticated
                    member within the current association.

                    Includes membership duration, current membership status,
                    contribution payment rate, paid and unpaid contributions,
                    overdue contributions, recorded upcoming due dates,
                    penalties and personal status change history.

                    Contribution amounts are grouped by currency.
                    Contributions are selected by period overlap.
                    Payment status reflects the current recorded status.
                    The member identity is resolved from the security context.

                    Use this tool when the user requests their own statistics.
                    Never use it to retrieve another member's information.
                    """
    )
    public PersonalStatisticsDto getPersonalStatistics(

            @ToolParam(
                    description = "Analysis start date in YYYY-MM-DD format"
            )
            String startDate,

            @ToolParam(
                    description = "Analysis end date in YYYY-MM-DD format"
            )
            String endDate,

            ToolContext toolContext) {

        Long associationId = getAssociationId(toolContext);

        securityUtils.checkAssociationAccess(associationId);

        securityUtils.checkPermission(
                associationId,
                Permission.PERSONAL_STATISTICS_READ
        );

        securityUtils.checkPermission(
                associationId,
                Permission.PERSONAL_CONTRIBUTION_READ
        );

        DateRange period = parsePeriod(startDate, endDate);

        return statisticsService.getPersonalStatistics(
                associationId,
                period.startDate(),
                period.endDate()
        );
    }

    @Tool(
            name = "get_platform_statistics",
            description = """
                    Retrieves global statistics across the entire platform.

                    Includes association counts, user statistics, role
                    assignments, membership statistics, contribution
                    performance, project performance, financial aggregates
                    and individual association comparisons.

                    Identifies overdue projects, budget overruns and
                    projects with exhausted budgets.

                    Financial amounts are grouped by currency.
                    Project budgets and expenses are cumulative amounts.
                    Current statuses are not historical snapshots.

                    Use this tool for platform-wide reports, association
                    comparisons and global performance analysis.

                    Restricted exclusively to super admins operating
                    within the platform scope.
                    """
    )
    public PlatformStatisticsDto getPlatformStatistics(

            @ToolParam(
                    description = "Analysis start date in YYYY-MM-DD format"
            )
            String startDate,

            @ToolParam(
                    description = "Analysis end date in YYYY-MM-DD format"
            )
            String endDate,

            ToolContext toolContext) {

        securityUtils.checkSuperAdminAccess();

        if (toolContext == null
                || toolContext.getContext() == null
                || toolContext.getContext().get("associationId") != null) {

            throw new AccessDeniedException(
                    "Platform statistics require a platform-level context"
            );
        }

        DateRange period = parsePeriod(startDate, endDate);

        return statisticsService.getPlatformStatistics(
                period.startDate(),
                period.endDate()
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

    private DateRange parsePeriod(
            String startDate,
            String endDate) {

        if (startDate == null || startDate.isBlank()
                || endDate == null || endDate.isBlank()) {

            throw new IllegalArgumentException(
                    "Start date and end date are required"
            );
        }

        LocalDate start;
        LocalDate end;

        try {

            start = LocalDate.parse(startDate.trim());
            end = LocalDate.parse(endDate.trim());

        } catch (DateTimeParseException exception) {

            throw new IllegalArgumentException(
                    "Dates must use the YYYY-MM-DD format",
                    exception
            );
        }

        if (end.isBefore(start)) {

            throw new IllegalArgumentException(
                    "End date must not be before start date"
            );
        }

        return new DateRange(start, end);
    }

    private record DateRange(
            LocalDate startDate,
            LocalDate endDate
    ) {
    }
}