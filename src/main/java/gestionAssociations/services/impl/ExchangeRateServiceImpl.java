package gestionAssociations.services.impl;

import gestionAssociations.dto.ExchangeRateDto;
import gestionAssociations.entity.ExchangeRateEntity;
import gestionAssociations.exception.ExchangeRateNotFoundException;
import gestionAssociations.mapper.ExchangeRateMapper;
import gestionAssociations.repository.ExchangeRateRepository;
import gestionAssociations.security.SecurityUtils;
import gestionAssociations.services.ExchangeRateService;
import gestionAssociations.utils.CurrencyUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

@Slf4j
@Service
@Validated
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ExchangeRateServiceImpl implements ExchangeRateService {
    static final BigDecimal EUR_XOF_RATE = new BigDecimal("655.957");
    ExchangeRateRepository exchangeRateRepository;
    ExchangeRateMapper exchangeRateMapper;
    SecurityUtils securityUtils;

    @Override
    public ExchangeRateDto createExchangeRate(ExchangeRateDto dto) {
        if (!securityUtils.isSuperAdmin()) {
            throw new AccessDeniedException("Only SUPER_ADMIN can register exchange rates");
        }
        String source = CurrencyUtils.normalize(dto.getSourceCurrency());
        String target = CurrencyUtils.normalize(dto.getTargetCurrency());
        if (source.equals(target)) {
            throw new IllegalArgumentException("Source and target currencies must be different");
        }
        validateDate(dto.getEffectiveAt());
        if (resolveFixedRate(source, target) != null) {
            throw new IllegalArgumentException("This currency pair uses a built-in fixed parity");
        }
        ExchangeRateEntity entity = exchangeRateMapper.toEntity(dto);
        entity.setSourceCurrency(source);
        entity.setTargetCurrency(target);
        entity.setSource(dto.getSource().trim());
        ExchangeRateEntity saved = exchangeRateRepository.save(entity);
        log.info("Exchange rate registered - id: {}, pair: {}/{}", saved.getId(), source, target);
        return exchangeRateMapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true, noRollbackFor = ExchangeRateNotFoundException.class)
    public ExchangeRateDto getExchangeRate(String sourceCurrency, String targetCurrency, LocalDateTime effectiveAt) {
        String source = CurrencyUtils.normalize(sourceCurrency);
        String target = CurrencyUtils.normalize(targetCurrency);
        validateDate(effectiveAt);
        if (source.equals(target)) {
            return buildRate(source, target, BigDecimal.ONE, effectiveAt, "IDENTITY");
        }
        BigDecimal fixedRate = resolveFixedRate(source, target);
        // Current official parity, not a transfer provider quote.
        if (fixedRate != null) {
            return buildRate(source, target, fixedRate, effectiveAt, "OFFICIAL_PARITY");
        }
        return exchangeRateRepository
                .findFirstBySourceCurrencyAndTargetCurrencyAndEffectiveAtLessThanEqualOrderByEffectiveAtDescIdDesc(source, target, effectiveAt)
                .map(exchangeRateMapper::toDto)
                .orElseThrow(() -> new ExchangeRateNotFoundException("No exchange rate available for " + source + "/" + target + " at " + effectiveAt));
    }

    private void validateDate(LocalDateTime effectiveAt) {
        if (effectiveAt == null || effectiveAt.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("Exchange rate date must be present or past");
        }
    }

    private BigDecimal resolveFixedRate(String source, String target) {
        if ("EUR".equals(source) && ("XOF".equals(target) || "XAF".equals(target))) return EUR_XOF_RATE;
        if (("XOF".equals(source) || "XAF".equals(source)) && "EUR".equals(target)) {
            return BigDecimal.ONE.divide(EUR_XOF_RATE, 12, RoundingMode.HALF_UP);
        }
        return null;
    }

    private ExchangeRateDto buildRate(String source, String target, BigDecimal rate, LocalDateTime effectiveAt, String rateSource) {
        return ExchangeRateDto.builder().sourceCurrency(source).targetCurrency(target)
                .rate(rate).effectiveAt(effectiveAt).source(rateSource).build();
    }
}
