package gestionAssociations.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssociationStatisticsDto {

    private Long associationId;

    private String associationName;

    private LocalDate periodStart;

    private LocalDate periodEnd;

    private LocalDateTime generatedAt;

    private MemberStatistics members;

    private ContributionStatistics contributions;

    private ProjectStatistics projects;

    private List<MemberStatusChangeStatistics> memberStatusChanges;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MemberStatistics {

        private long totalMembers;

        private long activeMembers;

        private long inactiveMembers;

        private long newMembers;

        private BigDecimal activeMemberRate;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ContributionStatistics {

        private long eligibleMembers;

        private long paidMembers;

        private long unpaidMembers;

        private long overdueMembers;

        private BigDecimal paymentRate;

        private List<ContributionAmountStatistics> amountsByCurrency;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ContributionAmountStatistics {

        private String currency;

        private BigDecimal expectedAmount;

        private BigDecimal paidAmount;

        private BigDecimal outstandingAmount;

        private BigDecimal overdueAmount;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProjectStatistics {

        private long totalProjects;

        private long plannedProjects;

        private long ongoingProjects;

        private long completedProjects;

        private BigDecimal completionRate;

        private long overBudgetProjects;

        private List<ProjectBudgetStatistics> budgetsByCurrency;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProjectBudgetStatistics {

        private String currency;

        private BigDecimal totalBudget;

        private BigDecimal totalExpenses;

        private BigDecimal remainingBudget;

        private BigDecimal budgetUtilizationRate;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MemberStatusChangeStatistics {

        private String period;

        private long totalChanges;

        private Map<String, Long> changesByStatus;
    }
}