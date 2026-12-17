package gestionAssociations.services.impl;

import gestionAssociations.dto.PaiementDto;
import gestionAssociations.dto.PaiementRequestDto;
import gestionAssociations.entity.AssociationEntity;
import gestionAssociations.entity.CotisationEntity;
import gestionAssociations.entity.CotisationEntity.StatutCotisation;
import gestionAssociations.entity.PaiementEntity;
import gestionAssociations.exception.ResourceNotFoundException;
import gestionAssociations.mapper.PaiementMapper;
import gestionAssociations.repository.CotisationRepository;
import gestionAssociations.repository.PaiementRepository;
import gestionAssociations.security.SecurityUtils;
import gestionAssociations.services.PaiementService;
import gestionAssociations.utils.CurrencyUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Slf4j
@Service
@Validated
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PaiementServiceImpl implements PaiementService {

    static final String PAIEMENT = "Paiement";
    static final String COTISATION = "Cotisation";

    PaiementRepository paiementRepository;
    CotisationRepository cotisationRepository;
    PaiementMapper paiementMapper;
    SecurityUtils securityUtils;

    @Override
    public PaiementDto createPaiement(
            Long associationId,
            PaiementRequestDto dto) {

        securityUtils.checkAssociationAdminAccess(
                associationId
        );

        CotisationEntity cotisation =
                cotisationRepository.findByIdForUpdate(
                        dto.getCotisationId(),
                        associationId
                ).orElseThrow(() ->
                        new ResourceNotFoundException(
                                COTISATION,
                                dto.getCotisationId()
                        )
                );

        validateCotisation(cotisation);

        AssociationEntity association =
                cotisation.getAssociation();

        String referenceCurrency =
                resolveReferenceCurrency(association);

        String originalCurrency =
                CurrencyUtils.normalize(
                        dto.getDeviseOriginale()
                );

        String contributionCurrency =
                CurrencyUtils.normalize(
                        cotisation.getDevise()
                );

        // Initial release: payments use the contribution currency.
        if (!originalCurrency.equals(contributionCurrency)) {

            throw new IllegalArgumentException(
                    "Payment currency must match "
                            + "the contribution currency"
            );
        }

        String reference =
                dto.getReferencePaiement().trim();

        validatePaymentReference(
                associationId,
                reference
        );

        validatePaymentDate(dto.getDatePaiement());

        BigDecimal originalAmount =
                validateMonetaryAmount(
                        dto.getMontantOriginal(),
                        originalCurrency
                );

        if (originalAmount.signum() <= 0) {

            throw new IllegalArgumentException(
                    "Payment amount must be strictly positive"
            );
        }

        BigDecimal rate = resolveAppliedRate(
                dto,
                originalCurrency,
                referenceCurrency
        );

        String rateSource =
                originalCurrency.equals(referenceCurrency)
                        ? "IDENTITY"
                        : dto.getSourceTaux().trim();

        BigDecimal convertedAmount =
                CurrencyUtils.convert(
                        originalAmount,
                        rate,
                        referenceCurrency
                );

        if (convertedAmount.signum() <= 0) {
            throw new IllegalArgumentException("Converted payment amount must be strictly positive");
        }

        BigDecimal fees = validateMonetaryAmount(
                dto.getFraisTransfert() == null
                        ? BigDecimal.ZERO
                        : dto.getFraisTransfert(),
                referenceCurrency
        );

        BigDecimal netAmount =
                convertedAmount.subtract(fees);

        if (netAmount.signum() < 0) {

            throw new IllegalArgumentException(
                    "Transfer fees cannot exceed "
                            + "the converted amount"
            );
        }

        BigDecimal totalDue =
                resolveTotalDue(cotisation);

        BigDecimal alreadyPaid =
                paiementRepository.sumMontantImpute(
                        cotisation.getId(),
                        associationId,
                        contributionCurrency
                );

        BigDecimal remainingAmount =
                totalDue.subtract(alreadyPaid);

        if (remainingAmount.signum() <= 0) {

            throw new IllegalStateException(
                    "The contribution has already been settled"
            );
        }

        // Transfer fees are borne by the association.
        BigDecimal allocatedAmount = originalAmount;

        if (allocatedAmount.compareTo(remainingAmount) > 0) {

            throw new IllegalArgumentException(
                    "Payment exceeds the outstanding amount"
            );
        }

        validateStorageAmount(originalAmount);
        validateStorageAmount(convertedAmount);
        validateStorageAmount(fees);
        validateStorageAmount(netAmount);
        validateStorageAmount(allocatedAmount);

        PaiementEntity paiement =
                PaiementEntity.builder()
                        .association(association)
                        .cotisation(cotisation)
                        .montantOriginal(originalAmount)
                        .deviseOriginale(originalCurrency)
                        .deviseReference(referenceCurrency)
                        .tauxChange(rate)
                        .montantConverti(convertedAmount)
                        .fraisTransfert(fees)
                        .montantNetRecu(netAmount)
                        .montantImpute(allocatedAmount)
                        .deviseCotisation(contributionCurrency)
                        .referencePaiement(reference)
                        .sourceTaux(rateSource)
                        .datePaiement(dto.getDatePaiement())
                        .build();

        PaiementEntity saved =
                paiementRepository.saveAndFlush(paiement);

        BigDecimal totalPaid =
                alreadyPaid.add(allocatedAmount);

        updateCotisationStatus(
                cotisation,
                totalPaid,
                totalDue,
                saved
        );

        log.info(
                "Payment registered - id: {}, "
                        + "associationId: {}, cotisationId: {}",
                saved.getId(),
                associationId,
                cotisation.getId()
        );

        return paiementMapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public PaiementDto getPaiementById(
            Long associationId,
            Long paiementId) {

        securityUtils.checkAssociationAdminAccess(
                associationId
        );

        return paiementRepository
                .findByIdAndAssociationId(
                        paiementId,
                        associationId
                )
                .map(paiementMapper::toDto)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                PAIEMENT,
                                paiementId
                        )
                );
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PaiementDto> getPaiementsByAssociation(
            Long associationId,
            Pageable pageable) {

        securityUtils.checkAssociationAdminAccess(
                associationId
        );

        return paiementRepository
                .findByAssociationId(
                        associationId,
                        pageable
                )
                .map(paiementMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PaiementDto> getPaiementsByCotisation(
            Long associationId,
            Long cotisationId,
            Pageable pageable) {

        securityUtils.checkAssociationAdminAccess(
                associationId
        );

        return paiementRepository
                .findByCotisationIdAndAssociationId(
                        cotisationId,
                        associationId,
                        pageable
                )
                .map(paiementMapper::toDto);
    }

    private void validateCotisation(
            CotisationEntity cotisation) {

        if (cotisation.getStatut()
                == StatutCotisation.ANNULEE) {

            throw new IllegalStateException(
                    "Cancelled contributions cannot be paid"
            );
        }

        if (cotisation.getStatut()
                == StatutCotisation.PAYEE) {

            throw new IllegalStateException(
                    "The contribution is already paid"
            );
        }

        if (cotisation.getMontant() == null
                || cotisation.getMontant().signum() <= 0) {

            throw new IllegalStateException(
                    "Invalid contribution amount"
            );
        }
    }

    private String resolveReferenceCurrency(
            AssociationEntity association) {

        if (association.getReferenceCurrency() == null
                || association.getReferenceCurrency().isBlank()) {

            throw new IllegalStateException(
                    "The association must configure "
                            + "its reference currency"
            );
        }

        return CurrencyUtils.normalize(
                association.getReferenceCurrency()
        );
    }

    private BigDecimal resolveAppliedRate(
            PaiementRequestDto dto,
            String sourceCurrency,
            String targetCurrency) {

        if (sourceCurrency.equals(targetCurrency)) {

            if (dto.getTauxChange() != null
                    && dto.getTauxChange()
                    .compareTo(BigDecimal.ONE) != 0) {

                throw new IllegalArgumentException(
                        "Same-currency payments must use rate 1"
                );
            }

            return BigDecimal.ONE;
        }

        BigDecimal rate = dto.getTauxChange();

        if (rate == null || rate.signum() <= 0) {

            throw new IllegalArgumentException(
                    "The actual transfer exchange rate is required"
            );
        }

        if (dto.getSourceTaux() == null
                || dto.getSourceTaux().isBlank()) {

            throw new IllegalArgumentException(
                    "Exchange rate source is required"
            );
        }

        return rate;
    }

    private void validatePaymentReference(
            Long associationId,
            String reference) {

        if (reference.isBlank()) {

            throw new IllegalArgumentException(
                    "Payment reference is required"
            );
        }

        if (paiementRepository
                .existsByAssociationIdAndReferencePaiement(
                        associationId,
                        reference
                )) {

            throw new IllegalArgumentException(
                    "Payment reference already exists"
            );
        }
    }

    private void validatePaymentDate(
            LocalDateTime datePaiement) {

        if (datePaiement == null
                || datePaiement.isAfter(LocalDateTime.now())) {

            throw new IllegalArgumentException(
                    "Invalid payment date"
            );
        }
    }

    private BigDecimal resolveTotalDue(
            CotisationEntity cotisation) {

        BigDecimal penalty =
                cotisation.getMontantPenalite() == null
                        ? BigDecimal.ZERO
                        : cotisation.getMontantPenalite();

        if (penalty.signum() < 0) {

            throw new IllegalStateException(
                    "Invalid contribution penalty"
            );
        }

        return validateMonetaryAmount(
                cotisation.getMontant().add(penalty),
                cotisation.getDevise()
        );
    }

    private BigDecimal validateMonetaryAmount(
            BigDecimal amount,
            String currency) {

        if (amount == null || amount.signum() < 0) {

            throw new IllegalArgumentException(
                    "Amount must be non-negative"
            );
        }

        int fractionDigits =
                CurrencyUtils.getFractionDigits(currency);

        try {

            return amount.setScale(
                    fractionDigits,
                    RoundingMode.UNNECESSARY
            );

        } catch (ArithmeticException exception) {

            throw new IllegalArgumentException(
                    "Invalid monetary precision for "
                            + currency
            );
        }
    }

    private void validateStorageAmount(
            BigDecimal amount) {

        if (amount.scale() > 4
                || amount.abs().compareTo(
                new BigDecimal("1000000000000000")
        ) >= 0) {

            throw new IllegalArgumentException(
                    "Amount exceeds supported monetary precision"
            );
        }
    }

    private void updateCotisationStatus(
            CotisationEntity cotisation,
            BigDecimal totalPaid,
            BigDecimal totalDue,
            PaiementEntity paiement) {

        if (totalPaid.compareTo(totalDue) >= 0) {

            cotisation.setStatut(
                    StatutCotisation.PAYEE
            );

            cotisation.setDatePaiement(
                    paiement.getDatePaiement()
            );

            cotisation.setReferencePaiement(
                    paiement.getReferencePaiement()
            );

            return;
        }

        boolean overdue =
                cotisation.getDateEcheance() != null
                        && cotisation.getDateEcheance()
                        .isBefore(LocalDate.now());

        cotisation.setStatut(
                overdue
                        ? StatutCotisation.EN_RETARD
                        : StatutCotisation.EN_ATTENTE
        );
    }
}
