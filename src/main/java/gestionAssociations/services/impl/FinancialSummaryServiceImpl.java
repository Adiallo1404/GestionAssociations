package gestionAssociations.services.impl;

import gestionAssociations.exception.ExchangeRateNotFoundException;

import gestionAssociations.dto.CurrencyFinancialSummaryDto;
import gestionAssociations.dto.ExchangeRateDto;
import gestionAssociations.dto.FinancialSummaryDto;
import gestionAssociations.entity.AssociationEntity;
import gestionAssociations.entity.CotisationEntity;
import gestionAssociations.entity.CotisationEntity.StatutCotisation;
import gestionAssociations.entity.DepenseProjetEntity;
import gestionAssociations.entity.PaiementEntity;
import gestionAssociations.entity.ProjetEntity;
import gestionAssociations.exception.ResourceNotFoundException;
import gestionAssociations.repository.AssociationRepository;
import gestionAssociations.repository.CotisationRepository;
import gestionAssociations.security.SecurityUtils;
import gestionAssociations.services.ExchangeRateService;
import gestionAssociations.services.FinancialSummaryService;
import gestionAssociations.utils.CurrencyUtils;
import jakarta.persistence.EntityManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.TreeMap;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Transactional(
        readOnly = true,
        isolation = Isolation.REPEATABLE_READ
)
public class FinancialSummaryServiceImpl
        implements FinancialSummaryService {

    static final String ASSOCIATION = "Association";
    static final BigDecimal HUNDRED = new BigDecimal("100");

    AssociationRepository associationRepository;
    CotisationRepository cotisationRepository;
    ExchangeRateService exchangeRateService;
    SecurityUtils securityUtils;
    EntityManager entityManager;

    @Override
    public FinancialSummaryDto getFinancialSummary(
            Long associationId) {

        securityUtils.checkAssociationAdminAccess(associationId);

        log.info(
                "Generating financial summary - associationId: {}",
                associationId
        );

        AssociationEntity association =
                associationRepository.findById(associationId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        ASSOCIATION,
                                        associationId
                                )
                        );

        String referenceCurrency = CurrencyUtils.normalize(
                association.getReferenceCurrency()
        );

        LocalDateTime calculatedAt = LocalDateTime.now();

        List<String> warnings = new ArrayList<>();

        Map<String, CurrencyFinancialSummaryDto> breakdown =
                new TreeMap<>();

        List<CotisationEntity> cotisations =
                cotisationRepository.findByAssociationId(
                        associationId
                );

        List<PaiementEntity> paiements =
                findPayments(associationId);

        List<ProjetEntity> projets =
                association.getProjets();

        Map<Long, BigDecimal> allocatedPayments =
                new HashMap<>();

        BigDecimal totalGrossPayments = BigDecimal.ZERO;
        BigDecimal totalTransferFees = BigDecimal.ZERO;
        BigDecimal totalNetPayments = BigDecimal.ZERO;

        long paidContributions = 0;
        long pendingContributions = 0;
        long overdueContributions = 0;
        long cancelledContributions = 0;
        long partiallyPaidContributions = 0;
        long legacyPaidContributions = 0;

        boolean paymentTotalsComplete = true;
        boolean outstandingComplete = true;
        boolean projectTotalsComplete = true;

        // Aggregate recorded payments using historical amounts.
        for (PaiementEntity paiement : paiements) {

            String originalCurrency = normalizeCurrency(
                    paiement.getDeviseOriginale(),
                    "Payment " + paiement.getId(),
                    warnings
            );

            if (originalCurrency != null) {

                CurrencyFinancialSummaryDto currencySummary =
                        getCurrencySummary(
                                breakdown,
                                originalCurrency
                        );

                currencySummary.setTotalOriginalPayments(
                        currencySummary.getTotalOriginalPayments()
                                .add(zeroIfNull(
                                        paiement.getMontantOriginal()
                                ))
                );
            }

            CotisationEntity contribution = paiement.getCotisation();
            String currency = normalizeCurrency(contribution.getDevise(),
                    "Contribution " + contribution.getId(), warnings);
            if (!associationId.equals(contribution.getAssociation().getId())
                    || currency == null || !currency.equals(paiement.getDeviseCotisation())) {
                warnings.add("Payment " + paiement.getId() + " has an inconsistent allocation");
                outstandingComplete = false;
            } else {
                allocatedPayments.merge(contribution.getId(),
                        zeroIfNull(paiement.getMontantImpute()), BigDecimal::add);
            }

            if (!referenceCurrency.equals(
                    paiement.getDeviseReference())) {

                warnings.add(
                        "Payment " + paiement.getId()
                                + " uses a different reference currency"
                );

                paymentTotalsComplete = false;
                continue;
            }

            totalGrossPayments = totalGrossPayments.add(
                    zeroIfNull(paiement.getMontantConverti())
            );

            totalTransferFees = totalTransferFees.add(
                    zeroIfNull(paiement.getFraisTransfert())
            );

            totalNetPayments = totalNetPayments.add(
                    zeroIfNull(paiement.getMontantNetRecu())
            );
        }

        // Calculate outstanding contribution balances.
        for (CotisationEntity cotisation : cotisations) {

            StatutCotisation statut = cotisation.getStatut();

            BigDecimal amountPaid = allocatedPayments
                    .getOrDefault(
                            cotisation.getId(),
                            BigDecimal.ZERO
                    );

            if (statut == StatutCotisation.ANNULEE) {

                cancelledContributions++;

                if (amountPaid.signum() > 0) {
                    warnings.add(
                            "Cancelled contribution "
                                    + cotisation.getId()
                                    + " has recorded payments"
                    );
                }

                continue;
            }

            if (statut == StatutCotisation.PAYEE) {

                paidContributions++;

                if (amountPaid.signum() == 0) {
                    legacyPaidContributions++;
                    continue;
                }

            } else if (statut == StatutCotisation.EN_RETARD) {

                overdueContributions++;

            } else {

                pendingContributions++;
            }

            BigDecimal totalDue = zeroIfNull(
                    cotisation.getMontant()
            ).add(
                    zeroIfNull(cotisation.getMontantPenalite())
            );

            BigDecimal outstanding = totalDue
                    .subtract(amountPaid)
                    .max(BigDecimal.ZERO);

            if (statut == StatutCotisation.PAYEE
                    && outstanding.signum() > 0) {

                warnings.add(
                        "Paid contribution "
                                + cotisation.getId()
                                + " has an inconsistent payment balance"
                );

                outstandingComplete = false;
            }

            if (amountPaid.signum() > 0
                    && outstanding.signum() > 0) {

                partiallyPaidContributions++;
            }

            if (amountPaid.compareTo(totalDue) > 0) {

                warnings.add(
                        "Contribution " + cotisation.getId()
                                + " has an overpayment"
                );
            }

            String currency = normalizeCurrency(
                    cotisation.getDevise(),
                    "Contribution " + cotisation.getId(),
                    warnings
            );

            if (currency == null) {

                if (outstanding.signum() > 0) {
                    outstandingComplete = false;
                }

                continue;
            }

            CurrencyFinancialSummaryDto currencySummary =
                    getCurrencySummary(breakdown, currency);

            currencySummary.setTotalOutstandingContributions(
                    currencySummary
                            .getTotalOutstandingContributions()
                            .add(outstanding)
            );
        }

        // Aggregate project budgets and expenses.
        for (ProjetEntity projet : projets) {

            String currency = normalizeCurrency(
                    projet.getDevise(),
                    "Project " + projet.getId(),
                    warnings
            );

            if (currency == null) {
                projectTotalsComplete = false;
                continue;
            }

            CurrencyFinancialSummaryDto currencySummary =
                    getCurrencySummary(breakdown, currency);

            BigDecimal budget = zeroIfNull(
                    projet.getBudget()
            );

            if (projet.getBudget() == null) {

                warnings.add(
                        "Project " + projet.getId()
                                + " has no configured budget"
                );

                projectTotalsComplete = false;
            }

            BigDecimal expenses = BigDecimal.ZERO;

            if (projet.getDepenses() != null) {

                for (DepenseProjetEntity depense
                        : projet.getDepenses()) {

                    expenses = expenses.add(
                            zeroIfNull(depense.getMontant())
                    );
                }
            }

            currencySummary.setTotalProjectBudget(
                    currencySummary.getTotalProjectBudget()
                            .add(budget)
            );

            currencySummary.setTotalProjectExpenses(
                    currencySummary.getTotalProjectExpenses()
                            .add(expenses)
            );
        }

        BigDecimal totalOutstandingContributions =
                BigDecimal.ZERO;

        BigDecimal totalProjectBudget = BigDecimal.ZERO;
        BigDecimal totalProjectExpenses = BigDecimal.ZERO;

        // Consolidate balances using reporting exchange rates.
        for (CurrencyFinancialSummaryDto currencySummary
                : breakdown.values()) {

            currencySummary.setRemainingProjectBudget(
                    currencySummary.getTotalProjectBudget()
                            .subtract(
                                    currencySummary
                                            .getTotalProjectExpenses()
                            )
            );

            ExchangeRateDto exchangeRate = resolveExchangeRate(
                    currencySummary.getCurrency(),
                    referenceCurrency,
                    calculatedAt,
                    warnings
            );

            if (exchangeRate == null) {

                currencySummary.setConversionAvailable(false);

                if (currencySummary
                        .getTotalOutstandingContributions()
                        .signum() != 0) {

                    outstandingComplete = false;
                }

                if (currencySummary.getTotalProjectBudget()
                        .signum() != 0
                        || currencySummary.getTotalProjectExpenses()
                        .signum() != 0) {

                    projectTotalsComplete = false;
                }

                continue;
            }

            BigDecimal rate = exchangeRate.getRate();

            currencySummary.setExchangeRate(rate);
            currencySummary.setExchangeRateSource(
                    exchangeRate.getSource()
            );
            currencySummary.setExchangeRateEffectiveAt(
                    exchangeRate.getEffectiveAt()
            );
            currencySummary.setConversionAvailable(true);

            totalOutstandingContributions =
                    totalOutstandingContributions.add(
                            currencySummary
                                    .getTotalOutstandingContributions()
                                    .multiply(rate)
                    );

            totalProjectBudget = totalProjectBudget.add(
                    currencySummary.getTotalProjectBudget()
                            .multiply(rate)
            );

            totalProjectExpenses = totalProjectExpenses.add(
                    currencySummary.getTotalProjectExpenses()
                            .multiply(rate)
            );
        }

        totalGrossPayments = CurrencyUtils.round(
                totalGrossPayments,
                referenceCurrency
        );

        totalTransferFees = CurrencyUtils.round(
                totalTransferFees,
                referenceCurrency
        );

        totalNetPayments = CurrencyUtils.round(
                totalNetPayments,
                referenceCurrency
        );

        totalOutstandingContributions = CurrencyUtils.round(
                totalOutstandingContributions,
                referenceCurrency
        );

        totalProjectBudget = CurrencyUtils.round(
                totalProjectBudget,
                referenceCurrency
        );

        totalProjectExpenses = CurrencyUtils.round(
                totalProjectExpenses,
                referenceCurrency
        );

        BigDecimal remainingProjectBudget =
                totalProjectBudget.subtract(
                        totalProjectExpenses
                );

        BigDecimal budgetConsumptionPercentage =
                calculatePercentage(
                        totalProjectExpenses,
                        totalProjectBudget
                );

        if (legacyPaidContributions > 0) {

            warnings.add(
                    legacyPaidContributions
                            + " legacy paid contributions have no "
                            + "recorded payment history and are "
                            + "excluded from recorded payment totals"
            );
        }

        boolean consolidationComplete =
                paymentTotalsComplete
                        && outstandingComplete
                        && projectTotalsComplete
                        && warnings.isEmpty();

        FinancialSummaryDto summary =
                FinancialSummaryDto.builder()
                        .associationId(association.getId())
                        .associationName(association.getName())
                        .referenceCurrency(referenceCurrency)
                        .calculatedAt(calculatedAt)

                        .totalGrossPayments(
                                paymentTotalsComplete
                                        ? totalGrossPayments : null
                        )
                        .totalTransferFees(
                                paymentTotalsComplete
                                        ? totalTransferFees : null
                        )
                        .totalNetPayments(
                                paymentTotalsComplete
                                        ? totalNetPayments : null
                        )

                        .totalOutstandingContributions(
                                outstandingComplete
                                        ? totalOutstandingContributions
                                        : null
                        )

                        .totalProjectBudget(
                                projectTotalsComplete
                                        ? totalProjectBudget : null
                        )
                        .totalProjectExpenses(
                                projectTotalsComplete
                                        ? totalProjectExpenses : null
                        )
                        .remainingProjectBudget(
                                projectTotalsComplete
                                        ? remainingProjectBudget : null
                        )
                        .budgetConsumptionPercentage(
                                projectTotalsComplete
                                        ? budgetConsumptionPercentage
                                        : null
                        )

                        .totalContributions(cotisations.size())
                        .paidContributions(paidContributions)
                        .pendingContributions(pendingContributions)
                        .overdueContributions(overdueContributions)
                        .cancelledContributions(
                                cancelledContributions
                        )

                        .totalPayments(paiements.size())
                        .partiallyPaidContributions(
                                partiallyPaidContributions
                        )
                        .legacyPaidContributions(
                                legacyPaidContributions
                        )

                        .totalProjects(projets.size())
                        .consolidationComplete(
                                consolidationComplete
                        )
                        .currencyBreakdown(
                                new ArrayList<>(breakdown.values())
                        )
                        .warnings(warnings)
                        .build();

        log.info(
                "Financial summary generated - associationId: {}, "
                        + "currency: {}, complete: {}",
                associationId,
                referenceCurrency,
                consolidationComplete
        );

        return summary;
    }

    // Loads payments within the association scope.
    private List<PaiementEntity> findPayments(
            Long associationId) {

        return entityManager.createQuery("""
                SELECT p
                FROM PaiementEntity p
                JOIN FETCH p.cotisation
                WHERE p.association.id = :associationId
                """, PaiementEntity.class)
                .setParameter(
                        "associationId",
                        associationId
                )
                .getResultList();
    }

    // Initializes financial totals for a currency.
    private CurrencyFinancialSummaryDto getCurrencySummary(
            Map<String, CurrencyFinancialSummaryDto> breakdown,
            String currency) {

        return breakdown.computeIfAbsent(
                currency,
                key -> CurrencyFinancialSummaryDto.builder()
                        .currency(key)
                        .totalOriginalPayments(BigDecimal.ZERO)
                        .totalOutstandingContributions(
                                BigDecimal.ZERO
                        )
                        .totalProjectBudget(BigDecimal.ZERO)
                        .totalProjectExpenses(BigDecimal.ZERO)
                        .remainingProjectBudget(BigDecimal.ZERO)
                        .conversionAvailable(false)
                        .build()
        );
    }

    // Resolves reporting rates without inventing missing values.
    private ExchangeRateDto resolveExchangeRate(
            String sourceCurrency,
            String targetCurrency,
            LocalDateTime calculatedAt,
            List<String> warnings) {

        try {

            return exchangeRateService.getExchangeRate(
                    sourceCurrency,
                    targetCurrency,
                    calculatedAt
            );

        } catch (ExchangeRateNotFoundException exception) {

            warnings.add(
                    "Exchange rate unavailable for "
                            + sourceCurrency
                            + "/"
                            + targetCurrency
            );

            return null;
        }
    }

    // Reports invalid currencies in existing financial records.
    private String normalizeCurrency(
            String currency,
            String resource,
            List<String> warnings) {

        try {

            return CurrencyUtils.normalize(currency);

        } catch (IllegalArgumentException exception) {

            warnings.add(
                    resource + " has a missing or invalid currency"
            );

            return null;
        }
    }

    private BigDecimal calculatePercentage(
            BigDecimal amount,
            BigDecimal total) {

        if (total.signum() <= 0) {
            return null;
        }

        return amount.multiply(HUNDRED)
                .divide(
                        total,
                        2,
                        RoundingMode.HALF_UP
                );
    }

    private BigDecimal zeroIfNull(BigDecimal value) {

        return value == null
                ? BigDecimal.ZERO
                : value;
    }
}
