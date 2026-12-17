package gestionAssociations.repository;

import gestionAssociations.entity.ExchangeRateEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface ExchangeRateRepository
        extends JpaRepository<ExchangeRateEntity, Long> {

    Optional<ExchangeRateEntity>
    findFirstBySourceCurrencyAndTargetCurrencyAndEffectiveAtLessThanEqualOrderByEffectiveAtDescIdDesc(
            String sourceCurrency,
            String targetCurrency,
            LocalDateTime effectiveAt
    );
}