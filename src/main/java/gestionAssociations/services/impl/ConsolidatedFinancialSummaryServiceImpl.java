package gestionAssociations.services.impl;

import gestionAssociations.dto.ConsolidatedFinancialSummaryDto;
import gestionAssociations.dto.ConsolidatedFinancialSummaryDto.Section;
import gestionAssociations.dto.ConsolidatedFinancialSummaryDto.Totals;
import gestionAssociations.dto.ExchangeRateDto;
import gestionAssociations.dto.FinancialSummaryDto;
import gestionAssociations.entity.AssociationEntity;
import gestionAssociations.enums.Permission;
import gestionAssociations.exception.ExchangeRateNotFoundException;
import gestionAssociations.exception.ResourceNotFoundException;
import gestionAssociations.repository.AssociationRepository;
import gestionAssociations.security.SecurityUtils;
import gestionAssociations.services.ConsolidatedFinancialSummaryService;
import gestionAssociations.services.ExchangeRateService;
import gestionAssociations.services.FinancialSummaryService;
import gestionAssociations.utils.CurrencyUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
public class ConsolidatedFinancialSummaryServiceImpl implements ConsolidatedFinancialSummaryService {

    private final AssociationRepository associationRepository;
    private final FinancialSummaryService financialSummaryService;
    private final ExchangeRateService exchangeRateService;
    private final SecurityUtils securityUtils;

    @Override
    public ConsolidatedFinancialSummaryDto getConsolidatedFinancialSummary(Long associationId) {
        securityUtils.checkAssociationAdminAccess(associationId);
        securityUtils.checkPermission(associationId, Permission.ASSOCIATION_FINANCIAL_READ);

        AssociationEntity root = loadAssociation(associationId);
        String targetCurrency = CurrencyUtils.normalize(root.getReferenceCurrency());
        LocalDateTime calculatedAt = LocalDateTime.now();

        List<String> warnings = new ArrayList<>();
        List<Section> sections = new ArrayList<>();
        List<Totals> unroundedTotals = new ArrayList<>();
        Map<String, Optional<ExchangeRateDto>> rates = new HashMap<>();

        // Visit each node once. Query IDs only until access is verified.
        ArrayDeque<Long> queue = new ArrayDeque<>();
        Set<Long> visited = new HashSet<>();
        queue.add(associationId);
        boolean scopeComplete = true;
        boolean hierarchyValid = true;

        while (!queue.isEmpty()) {
            Long id = queue.removeFirst();
            if (!visited.add(id)) {
                hierarchyValid = false;
                continue;
            }

            queue.addAll(associationRepository.findChildIds(id));
            // Being an administrator of a parent never grants access to a child.
            if (!id.equals(associationId)
                    && (!securityUtils.isAssociationAdmin(id)
                    || !securityUtils.hasPermission(id, Permission.ASSOCIATION_FINANCIAL_READ))) {
                scopeComplete = false;
                continue;
            }

            AssociationEntity association = id.equals(associationId) ? root : loadAssociation(id);
            String sourceCurrency;
            try {
                sourceCurrency = CurrencyUtils.normalize(association.getReferenceCurrency());
            } catch (IllegalArgumentException ex) {
                warnings.add("Association " + id + " has no valid reference currency.");
                Totals unavailable = unavailableTotals();
                unroundedTotals.add(unavailable);
                sections.add(new Section(id, association.getName(), null, null, null, unavailable, false));
                continue;
            }

            FinancialSummaryDto local = financialSummaryService.getFinancialSummary(id);
            if (local.getWarnings() != null) {
                for (String warning : local.getWarnings()) {
                    warnings.add("Association " + id + ": " + warning);
                }
            }

            Optional<ExchangeRateDto> rate = rates.computeIfAbsent(sourceCurrency,
                    source -> resolveRate(source, targetCurrency, calculatedAt));
            BigDecimal factor = rate.map(ExchangeRateDto::getRate).orElse(null);
            boolean needsRate = requiresConversion(local);
            if (factor == null && needsRate) {
                warnings.add("Association " + id + ": exchange rate unavailable for "
                        + sourceCurrency + "/" + targetCurrency + ".");
            }

            Totals raw = convert(local, factor);
            unroundedTotals.add(raw);

            boolean complete = local.isConsolidationComplete() && (factor != null || !needsRate);
            sections.add(new Section(id, association.getName(), sourceCurrency, local,
                    rate.orElse(null), round(raw, targetCurrency), complete));
        }

        if (!scopeComplete) {
            warnings.add("The report is restricted to associations with authorized financial access.");
        }
        if (!hierarchyValid) {
            warnings.add("An inconsistent hierarchy was detected; repeated associations were excluded.");
        }

        Totals totals = round(sum(unroundedTotals), targetCurrency);
        boolean complete = scopeComplete && hierarchyValid
                && sections.stream().allMatch(Section::consolidationComplete);

        return new ConsolidatedFinancialSummaryDto(
                associationId, root.getName(), targetCurrency, calculatedAt,
                scopeComplete && hierarchyValid, complete, totals,
                List.copyOf(sections), List.copyOf(warnings));
    }

    private AssociationEntity loadAssociation(Long id) {
        return associationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Association", id));
    }

    private Optional<ExchangeRateDto> resolveRate(String source, String target, LocalDateTime at) {
        try {
            ExchangeRateDto rate = exchangeRateService.getExchangeRate(source, target, at);
            if (rate == null || rate.getRate() == null || rate.getRate().signum() <= 0) {
                return Optional.empty();
            }
            return Optional.of(rate);
        } catch (ExchangeRateNotFoundException ex) {
            return Optional.empty();
        }
    }

    private boolean requiresConversion(FinancialSummaryDto local) {
        return java.util.stream.Stream.of(local.getTotalGrossPayments(), local.getTotalTransferFees(),
                        local.getTotalNetPayments(), local.getTotalOutstandingContributions(),
                        local.getTotalProjectBudget(), local.getTotalProjectExpenses())
                .anyMatch(value -> value != null && value.signum() != 0);
    }

    private BigDecimal multiply(BigDecimal value, BigDecimal factor) {
        if (value == null) return null;
        if (value.signum() == 0) return BigDecimal.ZERO;
        return factor == null ? null : value.multiply(factor);
    }

    private Totals convert(FinancialSummaryDto local, BigDecimal factor) {
        return new Totals(
                multiply(local.getTotalGrossPayments(), factor),
                multiply(local.getTotalTransferFees(), factor),
                multiply(local.getTotalNetPayments(), factor),
                multiply(local.getTotalOutstandingContributions(), factor),
                multiply(local.getTotalProjectBudget(), factor),
                multiply(local.getTotalProjectExpenses(), factor),
                null, null,
                local.getTotalContributions(), local.getPaidContributions(),
                local.getPendingContributions(), local.getOverdueContributions(),
                local.getCancelledContributions(), local.getTotalPayments(),
                local.getPartiallyPaidContributions(), local.getLegacyPaidContributions(),
                local.getTotalProjects());
    }

    private Totals unavailableTotals() {
        return new Totals(null, null, null, null, null, null, null, null,
                null, null, null, null, null, null, null, null, null);
    }

    private BigDecimal sumMoney(List<Totals> rows, Function<Totals, BigDecimal> getter) {
        BigDecimal result = BigDecimal.ZERO;
        for (Totals row : rows) {
            BigDecimal value = getter.apply(row);
            if (value == null) return null;
            result = result.add(value);
        }
        return result;
    }

    private Long sumCount(List<Totals> rows, Function<Totals, Long> getter) {
        long result = 0L;
        for (Totals row : rows) {
            Long value = getter.apply(row);
            if (value == null) return null;
            result = Math.addExact(result, value);
        }
        return result;
    }

    private Totals sum(List<Totals> rows) {
        return new Totals(
                sumMoney(rows, Totals::totalGrossPayments),
                sumMoney(rows, Totals::totalTransferFees),
                sumMoney(rows, Totals::totalNetPayments),
                sumMoney(rows, Totals::totalOutstandingContributions),
                sumMoney(rows, Totals::totalProjectBudget),
                sumMoney(rows, Totals::totalProjectExpenses),
                null, null,
                sumCount(rows, Totals::totalContributions),
                sumCount(rows, Totals::paidContributions),
                sumCount(rows, Totals::pendingContributions),
                sumCount(rows, Totals::overdueContributions),
                sumCount(rows, Totals::cancelledContributions),
                sumCount(rows, Totals::totalPayments),
                sumCount(rows, Totals::partiallyPaidContributions),
                sumCount(rows, Totals::legacyPaidContributions),
                sumCount(rows, Totals::totalProjects));
    }

    private BigDecimal roundMoney(BigDecimal value, String currency) {
        return value == null ? null : CurrencyUtils.round(value, currency);
    }

    private Totals round(Totals raw, String currency) {
        BigDecimal budget = roundMoney(raw.totalProjectBudget(), currency);
        BigDecimal expenses = roundMoney(raw.totalProjectExpenses(), currency);
        BigDecimal remaining = budget == null || expenses == null ? null : budget.subtract(expenses);
        BigDecimal percentage = raw.totalProjectBudget() == null || raw.totalProjectExpenses() == null
                || raw.totalProjectBudget().signum() <= 0 ? null
                : raw.totalProjectExpenses().multiply(BigDecimal.valueOf(100))
                .divide(raw.totalProjectBudget(), 2, RoundingMode.HALF_UP);

        return new Totals(
                roundMoney(raw.totalGrossPayments(), currency),
                roundMoney(raw.totalTransferFees(), currency),
                roundMoney(raw.totalNetPayments(), currency),
                roundMoney(raw.totalOutstandingContributions(), currency),
                budget, expenses, remaining, percentage,
                raw.totalContributions(), raw.paidContributions(), raw.pendingContributions(),
                raw.overdueContributions(), raw.cancelledContributions(), raw.totalPayments(),
                raw.partiallyPaidContributions(), raw.legacyPaidContributions(), raw.totalProjects());
    }
}
