package gestionAssociations.services.impl;

import gestionAssociations.dto.*;
import gestionAssociations.dto.filter.*;
import gestionAssociations.entity.CotisationEntity.StatutCotisation;
import gestionAssociations.entity.UserEntity.GlobalRole;
import gestionAssociations.enums.Permission;
import gestionAssociations.enums.StatutProjet;
import gestionAssociations.security.SecurityUtils;
import gestionAssociations.services.*;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class StatisticsServiceImpl implements StatisticsService {

    private static final int PAGE_SIZE = 200;

    AssociationService associationService;
    MemberService memberService;
    CotisationService cotisationService;
    ProjetService projetService;
    MemberHistoryService memberHistoryService;
    UserService userService;
    UserAssociationRoleService userAssociationRoleService;
    SecurityUtils securityUtils;

    @Override
    public AssociationStatisticsDto getAssociationStatistics(
            Long associationId,
            LocalDate startDate,
            LocalDate endDate) {

        validateAssociationId(associationId);
        validatePeriod(startDate, endDate);

        securityUtils.checkAssociationAdminAccess(associationId);

        securityUtils.checkPermission(
                associationId,
                Permission.ASSOCIATION_STATISTICS_READ
        );

        securityUtils.checkPermission(
                associationId,
                Permission.ASSOCIATION_FINANCIAL_READ
        );

        securityUtils.checkPermission(
                associationId,
                Permission.MEMBER_READ
        );

        securityUtils.checkPermission(
                associationId,
                Permission.CONTRIBUTION_READ
        );

        securityUtils.checkPermission(
                associationId,
                Permission.UNPAID_MEMBER_READ
        );

        securityUtils.checkPermission(
                associationId,
                Permission.PROJECT_READ
        );

        securityUtils.checkPermission(
                associationId,
                Permission.PROJECT_EXPENSE_READ
        );

        return buildAssociationStatistics(
                associationId,
                startDate,
                endDate,
                LocalDateTime.now()
        );
    }

    @Override
    public PersonalStatisticsDto getPersonalStatistics(
            Long associationId,
            LocalDate startDate,
            LocalDate endDate) {

        validateAssociationId(associationId);
        validatePeriod(startDate, endDate);

        securityUtils.checkAssociationAccess(associationId);

        securityUtils.checkPermission(
                associationId,
                Permission.PERSONAL_STATISTICS_READ
        );

        securityUtils.checkPermission(
                associationId,
                Permission.PERSONAL_CONTRIBUTION_READ
        );

        Long memberId = securityUtils.getCurrentMemberId();

        if (memberId == null) {
            throw new AccessDeniedException(
                    "The authenticated user is not linked to a member"
            );
        }

        MemberDto member = memberService.getMemberById(memberId);

        checkAssociationScope(
                associationId,
                member.getAssociationId()
        );

        AssociationDto association =
                associationService.getAssociationById(associationId);

        LocalDateTime generatedAt = LocalDateTime.now();

        List<CotisationDto> contributions = loadContributions(
                associationId,
                memberId,
                startDate,
                endDate
        );

        List<MemberHistoryDto> histories = loadMemberHistories(
                associationId,
                memberId,
                startDate,
                endDate
        );

        return PersonalStatisticsDto.builder()
                .associationId(associationId)
                .associationName(association.getName())
                .memberId(memberId)
                .firstName(member.getFirstName())
                .lastName(member.getLastName())
                .periodStart(startDate)
                .periodEnd(endDate)
                .generatedAt(generatedAt)
                .membership(buildMembershipStatistics(
                        member,
                        generatedAt.toLocalDate()
                ))
                .contributions(buildPersonalContributionStatistics(
                        contributions,
                        generatedAt.toLocalDate()
                ))
                .history(buildPersonalHistoryStatistics(histories))
                .build();
    }

    @Override
    public PlatformStatisticsDto getPlatformStatistics(
            LocalDate startDate,
            LocalDate endDate) {

        securityUtils.checkSuperAdminAccess();

        validatePeriod(startDate, endDate);

        LocalDateTime generatedAt = LocalDateTime.now();

        List<AssociationDto> associations = loadAllPages(
                pageable -> associationService.getAssociationsByFilters(
                        new AssociationFilter(),
                        pageable
                )
        );

        List<UserDto> users = loadAllPages(
                pageable -> userService.searchUsers(
                        new UserFilter(),
                        pageable
                )
        );

        List<AssociationStatisticsDto> statistics =
                new ArrayList<>();

        List<PlatformStatisticsDto.AssociationOverview> overviews =
                new ArrayList<>();

        for (AssociationDto association : associations) {

            AssociationStatisticsDto associationStatistics =
                    buildAssociationStatistics(
                            association.getId(),
                            startDate,
                            endDate,
                            generatedAt
                    );

            statistics.add(associationStatistics);

            overviews.add(buildAssociationOverview(
                    association,
                    associationStatistics,
                    loadProjects(
                            association.getId(),
                            startDate,
                            endDate
                    ),
                    generatedAt.toLocalDate()
            ));
        }

        return PlatformStatisticsDto.builder()
                .periodStart(startDate)
                .periodEnd(endDate)
                .generatedAt(generatedAt)
                .associations(buildPlatformAssociationStatistics(
                        associations,
                        statistics,
                        startDate,
                        endDate
                ))
                .users(buildPlatformUserStatistics(
                        users,
                        startDate,
                        endDate
                ))
                .members(aggregateMemberStatistics(statistics))
                .contributions(aggregateContributionStatistics(statistics))
                .projects(aggregateProjectStatistics(statistics))
                .associationOverviews(overviews)
                .build();
    }

    private AssociationStatisticsDto buildAssociationStatistics(
            Long associationId,
            LocalDate startDate,
            LocalDate endDate,
            LocalDateTime generatedAt) {

        AssociationDto association =
                associationService.getAssociationById(associationId);

        List<MemberDto> members = loadMembers(associationId);

        List<CotisationDto> contributions = loadContributions(
                associationId,
                null,
                startDate,
                endDate
        );

        List<MembreCotisationStatusDto> contributionTracking =
                cotisationService.getSuiviCotisationsParAssociation(
                        associationId,
                        startDate,
                        endDate
                );

        List<ProjetDto> projects = loadProjects(
                associationId,
                startDate,
                endDate
        );

        List<MemberHistoryDto> histories = loadMemberHistories(
                associationId,
                null,
                startDate,
                endDate
        );

        return AssociationStatisticsDto.builder()
                .associationId(associationId)
                .associationName(association.getName())
                .periodStart(startDate)
                .periodEnd(endDate)
                .generatedAt(generatedAt)
                .members(buildMemberStatistics(
                        members,
                        startDate,
                        endDate
                ))
                .contributions(buildContributionStatistics(
                        contributionTracking,
                        contributions,
                        generatedAt.toLocalDate()
                ))
                .projects(buildProjectStatistics(projects))
                .memberStatusChanges(buildMemberStatusChanges(histories))
                .build();
    }

    private List<MemberDto> loadMembers(Long associationId) {

        MemberFilter filter = MemberFilter.builder()
                .associationId(associationId)
                .build();

        List<MemberDto> members = loadAllPages(
                pageable -> memberService.getMembersByFilters(
                        filter,
                        pageable
                )
        );

        members.forEach(member -> checkAssociationScope(
                associationId,
                member.getAssociationId()
        ));

        return members;
    }

    private List<CotisationDto> loadContributions(
            Long associationId,
            Long memberId,
            LocalDate startDate,
            LocalDate endDate) {

        CotisationFilter filter = CotisationFilter.builder()
                .associationId(associationId)
                .memberId(memberId)
                .build();

        List<CotisationDto> contributions = loadAllPages(
                pageable -> cotisationService.getCotisationsByFilters(
                        filter,
                        pageable
                )
        );

        contributions.forEach(contribution -> {

            checkAssociationScope(
                    associationId,
                    contribution.getAssociationId()
            );

            if (memberId != null
                    && !Objects.equals(
                    memberId,
                    contribution.getMemberId()
            )) {

                throw new AccessDeniedException(
                        "Contribution does not belong to the authenticated member"
                );
            }
        });

        return contributions.stream()
                .filter(contribution ->
                        contribution.getStatut()
                                != StatutCotisation.ANNULEE
                )
                .filter(contribution -> overlapsPeriod(
                        contribution.getPeriodeDebut(),
                        contribution.getPeriodeFin(),
                        startDate,
                        endDate
                ))
                .toList();
    }

    private List<ProjetDto> loadProjects(
            Long associationId,
            LocalDate startDate,
            LocalDate endDate) {

        ProjetFilter filter = ProjetFilter.builder()
                .associationId(associationId)
                .build();

        List<ProjetDto> projects = loadAllPages(
                pageable -> projetService.getProjetsByFilters(
                        filter,
                        pageable
                )
        );

        projects.forEach(project -> checkAssociationScope(
                associationId,
                project.getAssociationId()
        ));

        return projects.stream()
                .filter(project -> overlapsPeriod(
                        project.getDateDebut(),
                        project.getDateFin(),
                        startDate,
                        endDate
                ))
                .toList();
    }

    private List<MemberHistoryDto> loadMemberHistories(
            Long associationId,
            Long memberId,
            LocalDate startDate,
            LocalDate endDate) {

        MemberHistoryFilter filter = MemberHistoryFilter.builder()
                .associationId(associationId)
                .memberId(memberId)
                .dateChangementFrom(startDate.atStartOfDay())
                .dateChangementTo(endDate.atTime(
                        23, 59, 59, 999_999_999
                ))
                .build();

        List<MemberHistoryDto> histories = loadAllPages(
                pageable -> memberHistoryService.getHistoriesByFilters(
                        filter,
                        pageable
                )
        );

        histories.forEach(history -> {

            checkAssociationScope(
                    associationId,
                    history.getAssociationId()
            );

            if (memberId != null
                    && !Objects.equals(
                    memberId,
                    history.getMemberId()
            )) {

                throw new AccessDeniedException(
                        "History does not belong to the authenticated member"
                );
            }
        });

        return histories;
    }

    private AssociationStatisticsDto.MemberStatistics
    buildMemberStatistics(
            List<MemberDto> members,
            LocalDate startDate,
            LocalDate endDate) {

        long totalMembers = members.size();

        long activeMembers = members.stream()
                .filter(member -> Boolean.TRUE.equals(member.getActive()))
                .count();

        long inactiveMembers = members.stream()
                .filter(member -> Boolean.FALSE.equals(member.getActive()))
                .count();

        long newMembers = members.stream()
                .filter(member -> isWithinPeriod(
                        member.getMembershipDate(),
                        startDate,
                        endDate
                ))
                .count();

        return AssociationStatisticsDto.MemberStatistics.builder()
                .totalMembers(totalMembers)
                .activeMembers(activeMembers)
                .inactiveMembers(inactiveMembers)
                .newMembers(newMembers)
                .activeMemberRate(percentage(
                        activeMembers,
                        totalMembers
                ))
                .build();
    }

    private AssociationStatisticsDto.ContributionStatistics
    buildContributionStatistics(
            List<MembreCotisationStatusDto> tracking,
            List<CotisationDto> contributions,
            LocalDate today) {

        Map<Long, List<MembreCotisationStatusDto>> byMember =
                tracking.stream()
                        .filter(item -> item.getMemberId() != null)
                        .collect(Collectors.groupingBy(
                                MembreCotisationStatusDto::getMemberId
                        ));

        long eligibleMembers = byMember.size();

        long paidMembers = byMember.values().stream()
                .filter(items -> items.stream().allMatch(
                        item -> Boolean.TRUE.equals(item.getACotise())
                ))
                .count();

        long overdueMembers = byMember.values().stream()
                .filter(items -> items.stream().anyMatch(
                        item -> !Boolean.TRUE.equals(item.getACotise())
                                && Boolean.TRUE.equals(item.getEnRetard())
                ))
                .count();

        return AssociationStatisticsDto.ContributionStatistics.builder()
                .eligibleMembers(eligibleMembers)
                .paidMembers(paidMembers)
                .unpaidMembers(eligibleMembers - paidMembers)
                .overdueMembers(overdueMembers)
                .paymentRate(percentage(
                        paidMembers,
                        eligibleMembers
                ))
                .amountsByCurrency(
                        buildContributionAmounts(contributions, today)
                )
                .build();
    }

    private List<AssociationStatisticsDto.ContributionAmountStatistics>
    buildContributionAmounts(
            List<CotisationDto> contributions,
            LocalDate today) {

        Map<String, List<CotisationDto>> grouped =
                contributions.stream()
                        .collect(Collectors.groupingBy(
                                contribution -> normalizeCurrency(
                                        contribution.getDevise()
                                ),
                                TreeMap::new,
                                Collectors.toList()
                        ));

        return grouped.entrySet().stream()
                .map(entry -> {

                    List<CotisationDto> items = entry.getValue();

                    BigDecimal expected = sum(
                            items,
                            CotisationDto::getMontant
                    );

                    BigDecimal paid = sum(
                            items.stream()
                                    .filter(this::isPaid)
                                    .toList(),
                            CotisationDto::getMontant
                    );

                    BigDecimal overdue = sum(
                            items.stream()
                                    .filter(item -> isOverdue(item, today))
                                    .toList(),
                            CotisationDto::getMontant
                    );

                    return AssociationStatisticsDto
                            .ContributionAmountStatistics.builder()
                            .currency(entry.getKey())
                            .expectedAmount(expected)
                            .paidAmount(paid)
                            .outstandingAmount(expected.subtract(paid))
                            .overdueAmount(overdue)
                            .build();
                })
                .toList();
    }

    private AssociationStatisticsDto.ProjectStatistics
    buildProjectStatistics(List<ProjetDto> projects) {

        long planned = countProjects(projects, StatutProjet.FUTUR);

        long ongoing = countProjects(projects, StatutProjet.EN_COURS);

        long completed = countProjects(projects, StatutProjet.TERMINE);

        long overBudget = projects.stream()
                .filter(this::isOverBudget)
                .count();

        return AssociationStatisticsDto.ProjectStatistics.builder()
                .totalProjects(projects.size())
                .plannedProjects(planned)
                .ongoingProjects(ongoing)
                .completedProjects(completed)
                .completionRate(percentage(
                        completed,
                        projects.size()
                ))
                .overBudgetProjects(overBudget)
                .budgetsByCurrency(buildProjectBudgets(projects))
                .build();
    }

    private List<AssociationStatisticsDto.ProjectBudgetStatistics>
    buildProjectBudgets(List<ProjetDto> projects) {

        Map<String, List<ProjetDto>> grouped = projects.stream()
                .collect(Collectors.groupingBy(
                        project -> normalizeCurrency(project.getDevise()),
                        TreeMap::new,
                        Collectors.toList()
                ));

        return grouped.entrySet().stream()
                .map(entry -> {

                    List<ProjetDto> items = entry.getValue();

                    boolean completeBudgetData = items.stream()
                            .allMatch(project ->
                                    project.getBudget() != null
                            );

                    boolean completeExpenseData = items.stream()
                            .allMatch(project ->
                                    project.getTotalDepenses() != null
                            );

                    BigDecimal budget = completeBudgetData
                            ? sum(items, ProjetDto::getBudget)
                            : null;

                    BigDecimal expenses = completeExpenseData
                            ? sum(items, ProjetDto::getTotalDepenses)
                            : null;

                    return AssociationStatisticsDto
                            .ProjectBudgetStatistics.builder()
                            .currency(entry.getKey())
                            .totalBudget(budget)
                            .totalExpenses(expenses)
                            .remainingBudget(
                                    budget != null && expenses != null
                                            ? budget.subtract(expenses)
                                            : null
                            )
                            .budgetUtilizationRate(
                                    percentage(expenses, budget)
                            )
                            .build();
                })
                .toList();
    }

    private List<AssociationStatisticsDto.MemberStatusChangeStatistics>
    buildMemberStatusChanges(List<MemberHistoryDto> histories) {

        Map<YearMonth, List<MemberHistoryDto>> grouped =
                histories.stream()
                        .filter(history ->
                                history.getDateChangement() != null
                        )
                        .collect(Collectors.groupingBy(
                                history -> YearMonth.from(
                                        history.getDateChangement()
                                ),
                                TreeMap::new,
                                Collectors.toList()
                        ));

        return grouped.entrySet().stream()
                .map(entry -> {

                    Map<String, Long> changesByStatus =
                            entry.getValue().stream()
                                    .filter(history ->
                                            history.getNouveauStatut() != null
                                    )
                                    .collect(Collectors.groupingBy(
                                            history -> history
                                                    .getNouveauStatut()
                                                    .name(),
                                            TreeMap::new,
                                            Collectors.counting()
                                    ));

                    return AssociationStatisticsDto
                            .MemberStatusChangeStatistics.builder()
                            .period(entry.getKey().toString())
                            .totalChanges(entry.getValue().size())
                            .changesByStatus(changesByStatus)
                            .build();
                })
                .toList();
    }

    private PersonalStatisticsDto.MembershipStatistics
    buildMembershipStatistics(
            MemberDto member,
            LocalDate today) {

        Long duration = member.getMembershipDate() != null
                ? Math.max(
                0L,
                ChronoUnit.DAYS.between(
                        member.getMembershipDate().toLocalDate(),
                        today
                )
        )
                : null;

        return PersonalStatisticsDto.MembershipStatistics.builder()
                .membershipDate(member.getMembershipDate())
                .active(member.getActive())
                .membershipDurationInDays(duration)
                .build();
    }

    private PersonalStatisticsDto.ContributionStatistics
    buildPersonalContributionStatistics(
            List<CotisationDto> contributions,
            LocalDate today) {

        long total = contributions.size();

        long paid = contributions.stream()
                .filter(this::isPaid)
                .count();

        long overdue = contributions.stream()
                .filter(item -> isOverdue(item, today))
                .count();

        LocalDate nextDueDate = contributions.stream()
                .filter(item -> !isPaid(item))
                .map(CotisationDto::getDateEcheance)
                .filter(Objects::nonNull)
                .filter(date -> !date.isBefore(today))
                .min(LocalDate::compareTo)
                .orElse(null);

        LocalDateTime lastPaymentDate = contributions.stream()
                .filter(this::isPaid)
                .map(CotisationDto::getDatePaiement)
                .filter(Objects::nonNull)
                .max(LocalDateTime::compareTo)
                .orElse(null);

        return PersonalStatisticsDto.ContributionStatistics.builder()
                .totalContributions(total)
                .paidContributions(paid)
                .unpaidContributions(total - paid)
                .overdueContributions(overdue)
                .paymentRate(percentage(paid, total))
                .nextDueDate(nextDueDate)
                .lastPaymentDate(lastPaymentDate)
                .amountsByCurrency(
                        buildPersonalContributionAmounts(
                                contributions,
                                today
                        )
                )
                .build();
    }

    private List<PersonalStatisticsDto.ContributionAmountStatistics>
    buildPersonalContributionAmounts(
            List<CotisationDto> contributions,
            LocalDate today) {

        List<AssociationStatisticsDto.ContributionAmountStatistics>
                amounts = buildContributionAmounts(
                contributions,
                today
        );

        Map<String, BigDecimal> penalties = new TreeMap<>();

        for (CotisationDto contribution : contributions) {

            penalties.merge(
                    normalizeCurrency(contribution.getDevise()),
                    zeroIfNull(contribution.getMontantPenalite()),
                    BigDecimal::add
            );
        }

        return amounts.stream()
                .map(amount -> PersonalStatisticsDto
                        .ContributionAmountStatistics.builder()
                        .currency(amount.getCurrency())
                        .expectedAmount(amount.getExpectedAmount())
                        .paidAmount(amount.getPaidAmount())
                        .outstandingAmount(amount.getOutstandingAmount())
                        .overdueAmount(amount.getOverdueAmount())
                        .totalPenaltyAmount(penalties.getOrDefault(
                                amount.getCurrency(),
                                BigDecimal.ZERO
                        ))
                        .build())
                .toList();
    }

    private PersonalStatisticsDto.MemberHistoryStatistics
    buildPersonalHistoryStatistics(List<MemberHistoryDto> histories) {

        MemberHistoryDto lastChange = histories.stream()
                .filter(history -> history.getDateChangement() != null)
                .max(Comparator.comparing(
                        MemberHistoryDto::getDateChangement
                ))
                .orElse(null);

        return PersonalStatisticsDto.MemberHistoryStatistics.builder()
                .totalStatusChanges(histories.size())
                .lastStatusChangeDate(
                        lastChange != null
                                ? lastChange.getDateChangement()
                                : null
                )
                .lastPreviousStatus(
                        lastChange != null
                                && lastChange.getAncienStatut() != null
                                ? lastChange.getAncienStatut().name()
                                : null
                )
                .lastNewStatus(
                        lastChange != null
                                && lastChange.getNouveauStatut() != null
                                ? lastChange.getNouveauStatut().name()
                                : null
                )
                .build();
    }

    private PlatformStatisticsDto.AssociationOverview
    buildAssociationOverview(
            AssociationDto association,
            AssociationStatisticsDto statistics,
            List<ProjetDto> projects,
            LocalDate today) {

        var members = statistics.getMembers();
        var contributions = statistics.getContributions();
        var projectStatistics = statistics.getProjects();

        long overdueProjects = projects.stream()
                .filter(project -> isProjectOverdue(project, today))
                .count();

        long exhaustedBudgetProjects = projects.stream()
                .filter(this::hasExhaustedBudget)
                .count();

        return PlatformStatisticsDto.AssociationOverview.builder()
                .associationId(association.getId())
                .associationName(association.getName())
                .city(association.getCity())
                .totalMembers(members.getTotalMembers())
                .activeMembers(members.getActiveMembers())
                .inactiveMembers(members.getInactiveMembers())
                .eligibleMembers(contributions.getEligibleMembers())
                .paidMembers(contributions.getPaidMembers())
                .unpaidMembers(contributions.getUnpaidMembers())
                .overdueMembers(contributions.getOverdueMembers())
                .paymentRate(contributions.getPaymentRate())
                .totalProjects(projectStatistics.getTotalProjects())
                .ongoingProjects(projectStatistics.getOngoingProjects())
                .completedProjects(projectStatistics.getCompletedProjects())
                .overdueProjects(overdueProjects)
                .overBudgetProjects(projectStatistics.getOverBudgetProjects())
                .projectsWithExhaustedBudget(exhaustedBudgetProjects)
                .projectCompletionRate(projectStatistics.getCompletionRate())
                .contributionAmountsByCurrency(
                        contributions.getAmountsByCurrency()
                )
                .projectBudgetsByCurrency(
                        projectStatistics.getBudgetsByCurrency()
                )
                .build();
    }

    private PlatformStatisticsDto.AssociationStatistics
    buildPlatformAssociationStatistics(
            List<AssociationDto> associations,
            List<AssociationStatisticsDto> statistics,
            LocalDate startDate,
            LocalDate endDate) {

        long total = associations.size();

        long newAssociations = associations.stream()
                .filter(association -> isWithinPeriod(
                        association.getDateCreation(),
                        startDate,
                        endDate
                ))
                .count();

        long withMembers = statistics.stream()
                .filter(item ->
                        item.getMembers().getTotalMembers() > 0
                )
                .count();

        long withProjects = statistics.stream()
                .filter(item ->
                        item.getProjects().getTotalProjects() > 0
                )
                .count();

        return PlatformStatisticsDto.AssociationStatistics.builder()
                .totalAssociations(total)
                .newAssociations(newAssociations)
                .associationsWithMembers(withMembers)
                .associationsWithoutMembers(total - withMembers)
                .associationsWithProjects(withProjects)
                .associationsWithoutProjects(total - withProjects)
                .build();
    }

    private PlatformStatisticsDto.UserStatistics
    buildPlatformUserStatistics(
            List<UserDto> users,
            LocalDate startDate,
            LocalDate endDate) {

        long activeUsers = users.stream()
                .filter(user -> Boolean.TRUE.equals(user.getActive()))
                .count();

        long inactiveUsers = users.stream()
                .filter(user -> Boolean.FALSE.equals(user.getActive()))
                .count();

        long newUsers = users.stream()
                .filter(user -> isWithinPeriod(
                        user.getDateCreation(),
                        startDate,
                        endDate
                ))
                .count();

        long roleAssignments = userAssociationRoleService
                .getRolesByFilters(
                        null,
                        null,
                        null,
                        PageRequest.of(0, 1)
                )
                .getTotalElements();

        return PlatformStatisticsDto.UserStatistics.builder()
                .totalUsers(users.size())
                .activeUsers(activeUsers)
                .inactiveUsers(inactiveUsers)
                .newUsers(newUsers)
                .superAdmins(countUsers(users, GlobalRole.SUPER_ADMIN))
                .admins(countUsers(users, GlobalRole.ADMIN))
                .regularUsers(countUsers(users, GlobalRole.USER))
                .totalRoleAssignments(roleAssignments)
                .build();
    }

    private AssociationStatisticsDto.MemberStatistics
    aggregateMemberStatistics(
            List<AssociationStatisticsDto> statistics) {

        long total = statistics.stream()
                .mapToLong(item -> item.getMembers().getTotalMembers())
                .sum();

        long active = statistics.stream()
                .mapToLong(item -> item.getMembers().getActiveMembers())
                .sum();

        long inactive = statistics.stream()
                .mapToLong(item -> item.getMembers().getInactiveMembers())
                .sum();

        long newMembers = statistics.stream()
                .mapToLong(item -> item.getMembers().getNewMembers())
                .sum();

        return AssociationStatisticsDto.MemberStatistics.builder()
                .totalMembers(total)
                .activeMembers(active)
                .inactiveMembers(inactive)
                .newMembers(newMembers)
                .activeMemberRate(percentage(active, total))
                .build();
    }

    private AssociationStatisticsDto.ContributionStatistics
    aggregateContributionStatistics(
            List<AssociationStatisticsDto> statistics) {

        long eligible = statistics.stream()
                .mapToLong(item ->
                        item.getContributions().getEligibleMembers()
                )
                .sum();

        long paid = statistics.stream()
                .mapToLong(item ->
                        item.getContributions().getPaidMembers()
                )
                .sum();

        long unpaid = statistics.stream()
                .mapToLong(item ->
                        item.getContributions().getUnpaidMembers()
                )
                .sum();

        long overdue = statistics.stream()
                .mapToLong(item ->
                        item.getContributions().getOverdueMembers()
                )
                .sum();

        Map<String, List<AssociationStatisticsDto.ContributionAmountStatistics>>
                grouped = statistics.stream()
                .flatMap(item ->
                        item.getContributions()
                                .getAmountsByCurrency()
                                .stream()
                )
                .collect(Collectors.groupingBy(
                        AssociationStatisticsDto
                                .ContributionAmountStatistics::getCurrency,
                        TreeMap::new,
                        Collectors.toList()
                ));

        var amounts = grouped.entrySet().stream()
                .map(entry -> {

                    var items = entry.getValue();

                    return AssociationStatisticsDto
                            .ContributionAmountStatistics.builder()
                            .currency(entry.getKey())
                            .expectedAmount(sum(
                                    items,
                                    AssociationStatisticsDto
                                            .ContributionAmountStatistics
                                            ::getExpectedAmount
                            ))
                            .paidAmount(sum(
                                    items,
                                    AssociationStatisticsDto
                                            .ContributionAmountStatistics
                                            ::getPaidAmount
                            ))
                            .outstandingAmount(sum(
                                    items,
                                    AssociationStatisticsDto
                                            .ContributionAmountStatistics
                                            ::getOutstandingAmount
                            ))
                            .overdueAmount(sum(
                                    items,
                                    AssociationStatisticsDto
                                            .ContributionAmountStatistics
                                            ::getOverdueAmount
                            ))
                            .build();
                })
                .toList();

        return AssociationStatisticsDto.ContributionStatistics.builder()
                .eligibleMembers(eligible)
                .paidMembers(paid)
                .unpaidMembers(unpaid)
                .overdueMembers(overdue)
                .paymentRate(percentage(paid, eligible))
                .amountsByCurrency(amounts)
                .build();
    }

    private AssociationStatisticsDto.ProjectStatistics
    aggregateProjectStatistics(
            List<AssociationStatisticsDto> statistics) {

        long total = statistics.stream()
                .mapToLong(item ->
                        item.getProjects().getTotalProjects()
                )
                .sum();

        long planned = statistics.stream()
                .mapToLong(item ->
                        item.getProjects().getPlannedProjects()
                )
                .sum();

        long ongoing = statistics.stream()
                .mapToLong(item ->
                        item.getProjects().getOngoingProjects()
                )
                .sum();

        long completed = statistics.stream()
                .mapToLong(item ->
                        item.getProjects().getCompletedProjects()
                )
                .sum();

        long overBudget = statistics.stream()
                .mapToLong(item ->
                        item.getProjects().getOverBudgetProjects()
                )
                .sum();

        Map<String, List<AssociationStatisticsDto.ProjectBudgetStatistics>>
                grouped = statistics.stream()
                .flatMap(item ->
                        item.getProjects()
                                .getBudgetsByCurrency()
                                .stream()
                )
                .collect(Collectors.groupingBy(
                        AssociationStatisticsDto
                                .ProjectBudgetStatistics::getCurrency,
                        TreeMap::new,
                        Collectors.toList()
                ));

        var budgets = grouped.entrySet().stream()
                .map(entry -> {

                    var items = entry.getValue();

                    BigDecimal budget = sumIfComplete(
                            items,
                            AssociationStatisticsDto
                                    .ProjectBudgetStatistics::getTotalBudget
                    );

                    BigDecimal expenses = sumIfComplete(
                            items,
                            AssociationStatisticsDto
                                    .ProjectBudgetStatistics::getTotalExpenses
                    );

                    return AssociationStatisticsDto
                            .ProjectBudgetStatistics.builder()
                            .currency(entry.getKey())
                            .totalBudget(budget)
                            .totalExpenses(expenses)
                            .remainingBudget(
                                    budget != null && expenses != null
                                            ? budget.subtract(expenses)
                                            : null
                            )
                            .budgetUtilizationRate(
                                    percentage(expenses, budget)
                            )
                            .build();
                })
                .toList();

        return AssociationStatisticsDto.ProjectStatistics.builder()
                .totalProjects(total)
                .plannedProjects(planned)
                .ongoingProjects(ongoing)
                .completedProjects(completed)
                .completionRate(percentage(completed, total))
                .overBudgetProjects(overBudget)
                .budgetsByCurrency(budgets)
                .build();
    }

    private boolean isPaid(CotisationDto contribution) {

        return contribution.getStatut() == StatutCotisation.PAYEE;
    }

    private boolean isOverdue(
            CotisationDto contribution,
            LocalDate today) {

        if (isPaid(contribution)
                || contribution.getStatut() == StatutCotisation.ANNULEE) {

            return false;
        }

        return contribution.getStatut() == StatutCotisation.EN_RETARD
                || (contribution.getDateEcheance() != null
                && contribution.getDateEcheance().isBefore(today));
    }

    private boolean isOverBudget(ProjetDto project) {

        return project.getBudget() != null
                && project.getTotalDepenses() != null
                && project.getTotalDepenses()
                .compareTo(project.getBudget()) > 0;
    }

    private boolean hasExhaustedBudget(ProjetDto project) {

        return project.getBudget() != null
                && project.getBudget().signum() > 0
                && project.getTotalDepenses() != null
                && project.getTotalDepenses()
                .compareTo(project.getBudget()) >= 0;
    }

    private boolean isProjectOverdue(
            ProjetDto project,
            LocalDate today) {

        return project.getStatut() != StatutProjet.TERMINE
                && project.getDateFin() != null
                && project.getDateFin().isBefore(today);
    }

    private long countProjects(
            List<ProjetDto> projects,
            StatutProjet status) {

        return projects.stream()
                .filter(project -> project.getStatut() == status)
                .count();
    }

    private long countUsers(
            List<UserDto> users,
            GlobalRole role) {

        return users.stream()
                .filter(user -> user.getGlobalRole() == role)
                .count();
    }

    private boolean overlapsPeriod(
            LocalDate itemStart,
            LocalDate itemEnd,
            LocalDate startDate,
            LocalDate endDate) {

        if (itemStart == null && itemEnd == null) {
            return false;
        }

        return (itemStart == null || !itemStart.isAfter(endDate))
                && (itemEnd == null || !itemEnd.isBefore(startDate));
    }

    private boolean isWithinPeriod(
            LocalDateTime date,
            LocalDate startDate,
            LocalDate endDate) {

        if (date == null) {
            return false;
        }

        LocalDate value = date.toLocalDate();

        return !value.isBefore(startDate)
                && !value.isAfter(endDate);
    }

    private BigDecimal percentage(long numerator, long denominator) {

        return percentage(
                BigDecimal.valueOf(numerator),
                BigDecimal.valueOf(denominator)
        );
    }

    private BigDecimal percentage(
            BigDecimal numerator,
            BigDecimal denominator) {

        if (numerator == null
                || denominator == null
                || denominator.signum() <= 0) {

            return null;
        }

        return numerator.multiply(BigDecimal.valueOf(100))
                .divide(denominator, 2, RoundingMode.HALF_UP);
    }

    private BigDecimal zeroIfNull(BigDecimal value) {

        return value != null ? value : BigDecimal.ZERO;
    }

    private String normalizeCurrency(String currency) {

        return currency == null || currency.isBlank()
                ? "UNSPECIFIED"
                : currency.trim().toUpperCase(Locale.ROOT);
    }

    private <T> BigDecimal sum(
            Collection<T> items,
            Function<T, BigDecimal> extractor) {

        return items.stream()
                .map(extractor)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private <T> BigDecimal sumIfComplete(
            Collection<T> items,
            Function<T, BigDecimal> extractor) {

        if (items.stream().map(extractor).anyMatch(Objects::isNull)) {
            return null;
        }

        return sum(items, extractor);
    }

    /**
     * Loads paginated data without requesting an unbounded page.
     */
    private <T> List<T> loadAllPages(
            Function<Pageable, Page<T>> loader) {

        List<T> results = new ArrayList<>();

        int pageNumber = 0;

        Page<T> page;

        do {

            page = loader.apply(PageRequest.of(
                    pageNumber,
                    PAGE_SIZE,
                    Sort.by(Sort.Direction.ASC, "id")
            ));

            results.addAll(page.getContent());

            pageNumber++;

        } while (page.hasNext());

        return results;
    }

    private void validateAssociationId(Long associationId) {

        if (associationId == null || associationId <= 0) {

            throw new IllegalArgumentException(
                    "A valid association ID is required"
            );
        }
    }

    private void validatePeriod(
            LocalDate startDate,
            LocalDate endDate) {

        if (startDate == null || endDate == null) {

            throw new IllegalArgumentException(
                    "Start date and end date are required"
            );
        }

        if (endDate.isBefore(startDate)) {

            throw new IllegalArgumentException(
                    "End date must not be before start date"
            );
        }
    }

    private void checkAssociationScope(
            Long expectedAssociationId,
            Long actualAssociationId) {

        if (!Objects.equals(
                expectedAssociationId,
                actualAssociationId
        )) {

            throw new AccessDeniedException(
                    "Resource does not belong to the authorized association"
            );
        }
    }
}