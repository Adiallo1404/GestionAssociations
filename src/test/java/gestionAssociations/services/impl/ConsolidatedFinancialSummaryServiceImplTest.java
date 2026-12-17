package gestionAssociations.services.impl;

import gestionAssociations.dto.ExchangeRateDto;
import gestionAssociations.dto.FinancialSummaryDto;
import gestionAssociations.entity.AssociationEntity;
import gestionAssociations.enums.Permission;
import gestionAssociations.exception.ExchangeRateNotFoundException;
import gestionAssociations.repository.AssociationRepository;
import gestionAssociations.security.SecurityUtils;
import gestionAssociations.services.ExchangeRateService;
import gestionAssociations.services.FinancialSummaryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class ConsolidatedFinancialSummaryServiceImplTest {

    private AssociationRepository associations;
    private FinancialSummaryService individual;
    private ExchangeRateService rates;
    private SecurityUtils security;
    private ConsolidatedFinancialSummaryServiceImpl service;

    @BeforeEach
    void setUp() {
        associations = mock(AssociationRepository.class);
        individual = mock(FinancialSummaryService.class);
        rates = mock(ExchangeRateService.class);
        security = mock(SecurityUtils.class);
        service = new ConsolidatedFinancialSummaryServiceImpl(associations, individual, rates, security);

        association(1L, "Parent", "EUR", "100");
        when(associations.findChildIds(anyLong())).thenReturn(List.of());
        when(rates.getExchangeRate(eq("EUR"), eq("EUR"), any(LocalDateTime.class)))
                .thenReturn(rate("EUR", "EUR", "1"));
        when(rates.getExchangeRate(eq("USD"), eq("EUR"), any(LocalDateTime.class)))
                .thenReturn(rate("USD", "EUR", "0.8"));
    }

    @Test
    void standaloneAssociationRetainsItsOwnFinancialTotals() {
        var result = service.getConsolidatedFinancialSummary(1L);
        assertThat(result.scopeComplete()).isTrue();
        assertThat(result.consolidationComplete()).isTrue();
        assertThat(result.sections()).hasSize(1);
        assertThat(result.totals().totalGrossPayments()).isEqualByComparingTo("100.00");
        assertThat(result.totals().totalNetPayments()).isEqualByComparingTo("90.00");
        assertThat(result.totals().budgetConsumptionPercentage()).isEqualByComparingTo("25.00");
    }

    @Test
    void convertsChildrenAndGrandchildrenAndDoesNotIncludeUnrelatedAssociations() {
        association(2L, "Section A", "USD", "200");
        association(3L, "Section B", "EUR", "50");
        association(4L, "Unrelated", "EUR", "10000");
        when(associations.findChildIds(1L)).thenReturn(List.of(2L));
        when(associations.findChildIds(2L)).thenReturn(List.of(3L));
        allow(2L);
        allow(3L);

        var result = service.getConsolidatedFinancialSummary(1L);

        assertThat(result.sections()).extracting(s -> s.associationId()).containsExactly(1L, 2L, 3L);
        assertThat(result.totals().totalGrossPayments()).isEqualByComparingTo("310.00");
        assertThat(result.totals().totalTransferFees()).isEqualByComparingTo("28.00");
        assertThat(result.totals().totalNetPayments()).isEqualByComparingTo("282.00");
        assertThat(result.totals().totalContributions()).isEqualTo(3L);
        assertThat(result.consolidationComplete()).isTrue();
        verify(individual, never()).getFinancialSummary(4L);
        verify(rates, times(1)).getExchangeRate(eq("EUR"), eq("EUR"), any(LocalDateTime.class));
    }

    @Test
    void missingExchangeRateDoesNotInventAMonetaryTotal() {
        association(2L, "Section", "USD", "200");
        when(associations.findChildIds(1L)).thenReturn(List.of(2L));
        allow(2L);
        when(rates.getExchangeRate(eq("USD"), eq("EUR"), any(LocalDateTime.class)))
                .thenThrow(new ExchangeRateNotFoundException("Missing"));

        var result = service.getConsolidatedFinancialSummary(1L);

        assertThat(result.scopeComplete()).isTrue();
        assertThat(result.consolidationComplete()).isFalse();
        assertThat(result.totals().totalGrossPayments()).isNull();
        assertThat(result.totals().totalContributions()).isEqualTo(2L);
        assertThat(result.sections().get(1).localSummary().getTotalGrossPayments())
                .isEqualByComparingTo("200");
        assertThat(result.warnings()).anyMatch(w -> w.contains("USD/EUR"));
    }

    @Test
    void unauthorizedChildIsNeverLoadedButAuthorizedDescendantCanBeIncluded() {
        association(2L, "Restricted section", "EUR", "999");
        association(3L, "Authorized section", "EUR", "50");
        when(associations.findChildIds(1L)).thenReturn(List.of(2L));
        when(associations.findChildIds(2L)).thenReturn(List.of(3L));
        when(security.isAssociationAdmin(2L)).thenReturn(true);
        // No financial permission on 2L.
        allow(3L);

        var result = service.getConsolidatedFinancialSummary(1L);

        assertThat(result.scopeComplete()).isFalse();
        assertThat(result.consolidationComplete()).isFalse();
        assertThat(result.sections()).extracting(s -> s.associationId()).containsExactly(1L, 3L);
        assertThat(result.totals().totalGrossPayments()).isEqualByComparingTo("150.00");
        assertThat(result.warnings()).noneMatch(w -> w.contains("Restricted section"));
        verify(associations, never()).findById(2L);
        verify(individual, never()).getFinancialSummary(2L);
    }

    @Test
    void rootPermissionIsCheckedBeforeReadingAnyAssociation() {
        doThrow(new AccessDeniedException("Denied"))
                .when(security).checkPermission(1L, Permission.ASSOCIATION_FINANCIAL_READ);

        assertThatThrownBy(() -> service.getConsolidatedFinancialSummary(1L))
                .isInstanceOf(AccessDeniedException.class);
        verifyNoInteractions(associations, individual, rates);
    }

    @Test
    void repeatedHierarchyNodeIsNotCountedTwice() {
        association(2L, "Section", "EUR", "200");
        when(associations.findChildIds(1L)).thenReturn(List.of(2L));
        when(associations.findChildIds(2L)).thenReturn(List.of(1L));
        allow(2L);

        var result = service.getConsolidatedFinancialSummary(1L);

        assertThat(result.consolidationComplete()).isFalse();
        assertThat(result.sections()).hasSize(2);
        assertThat(result.totals().totalGrossPayments()).isEqualByComparingTo("300.00");
        verify(individual, times(1)).getFinancialSummary(1L);
    }

    @Test
    void childWithoutReferenceCurrencyMarksTotalsUnavailable() {
        association(2L, "Legacy", null, "200");
        when(associations.findChildIds(1L)).thenReturn(List.of(2L));
        allow(2L);

        var result = service.getConsolidatedFinancialSummary(1L);
        assertThat(result.consolidationComplete()).isFalse();
        assertThat(result.totals().totalGrossPayments()).isNull();
        assertThat(result.totals().totalContributions()).isNull();
        assertThat(result.sections().get(1).localSummary()).isNull();
        verify(individual, never()).getFinancialSummary(2L);
    }

    private void allow(Long id) {
        when(security.isAssociationAdmin(id)).thenReturn(true);
        when(security.hasPermission(id, Permission.ASSOCIATION_FINANCIAL_READ)).thenReturn(true);
    }

    private void association(Long id, String name, String currency, String gross) {
        AssociationEntity association = new AssociationEntity();
        association.setId(id);
        association.setName(name);
        association.setReferenceCurrency(currency);
        when(associations.findById(id)).thenReturn(Optional.of(association));

        BigDecimal amount = new BigDecimal(gross);
        FinancialSummaryDto summary = FinancialSummaryDto.builder()
                .associationId(id).associationName(name).referenceCurrency(currency)
                .totalGrossPayments(amount).totalTransferFees(BigDecimal.TEN)
                .totalNetPayments(amount.subtract(BigDecimal.TEN))
                .totalOutstandingContributions(new BigDecimal("20"))
                .totalProjectBudget(new BigDecimal("100"))
                .totalProjectExpenses(new BigDecimal("25"))
                .totalContributions(1L).totalPayments(1L).totalProjects(1L)
                .consolidationComplete(true).warnings(List.of()).build();
        when(individual.getFinancialSummary(id)).thenReturn(summary);
    }

    private ExchangeRateDto rate(String source, String target, String value) {
        return ExchangeRateDto.builder().sourceCurrency(source).targetCurrency(target)
                .rate(new BigDecimal(value)).source("UNIT_TEST").effectiveAt(LocalDateTime.now()).build();
    }
}
