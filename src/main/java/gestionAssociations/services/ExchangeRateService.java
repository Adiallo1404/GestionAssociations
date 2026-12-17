package gestionAssociations.services;

import gestionAssociations.dto.ExchangeRateDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public interface ExchangeRateService {

    ExchangeRateDto createExchangeRate(
            @NotNull @Valid ExchangeRateDto dto
    );

    ExchangeRateDto getExchangeRate(
            String sourceCurrency,
            String targetCurrency,
            LocalDateTime effectiveAt
    );
}