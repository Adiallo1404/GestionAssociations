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
public class PersonalStatisticsDto {

    private Long associationId;

    private String associationName;

    private Long memberId;

    private String firstName;

    private String lastName;

    private LocalDate periodStart;

    private LocalDate periodEnd;

    private LocalDateTime generatedAt;

    private MembershipStatistics membership;

    private ContributionStatistics contributions;

    private MemberHistoryStatistics history;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MembershipStatistics {

        private LocalDateTime membershipDate;

        private Boolean active;

        private Long membershipDurationInDays;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ContributionStatistics {

        private long totalContributions;

        private long paidContributions;

        private long unpaidContributions;

        private long overdueContributions;

        private BigDecimal paymentRate;

        private LocalDate nextDueDate;

        private LocalDateTime lastPaymentDate;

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

        private BigDecimal totalPenaltyAmount;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MemberHistoryStatistics {

        private long totalStatusChanges;

        private LocalDateTime lastStatusChangeDate;

        private String lastPreviousStatus;

        private String lastNewStatus;
    }
}