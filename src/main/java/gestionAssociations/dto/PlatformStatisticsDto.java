package gestionAssociations.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlatformStatisticsDto {

    private LocalDate periodStart;

    private LocalDate periodEnd;

    private LocalDateTime generatedAt;

    private AssociationStatistics associations;

    private UserStatistics users;

    private AssociationStatisticsDto.MemberStatistics members;

    private AssociationStatisticsDto.ContributionStatistics contributions;

    private AssociationStatisticsDto.ProjectStatistics projects;

    private List<AssociationOverview> associationOverviews;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AssociationStatistics {

        private long totalAssociations;

        private long newAssociations;

        private long associationsWithMembers;

        private long associationsWithoutMembers;

        private long associationsWithProjects;

        private long associationsWithoutProjects;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserStatistics {

        private long totalUsers;

        private long activeUsers;

        private long inactiveUsers;

        private long newUsers;

        private long superAdmins;

        private long admins;

        private long regularUsers;

        private long totalRoleAssignments;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AssociationOverview {

        private Long associationId;

        private String associationName;

        private String city;

        private long totalMembers;

        private long activeMembers;

        private long inactiveMembers;

        private long eligibleMembers;

        private long paidMembers;

        private long unpaidMembers;

        private long overdueMembers;

        private BigDecimal paymentRate;

        private long totalProjects;

        private long ongoingProjects;

        private long completedProjects;

        private long overdueProjects;

        private long overBudgetProjects;

        private long projectsWithExhaustedBudget;

        private BigDecimal projectCompletionRate;

        private List<AssociationStatisticsDto.ContributionAmountStatistics>
                contributionAmountsByCurrency;

        private List<AssociationStatisticsDto.ProjectBudgetStatistics>
                projectBudgetsByCurrency;
    }
}