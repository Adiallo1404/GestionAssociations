package gestionAssociations.services.impl;

import gestionAssociations.repository.PaiementRepository;
import gestionAssociations.utils.CurrencyUtils;
import java.math.RoundingMode;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;

import gestionAssociations.dto.CotisationDto;
import gestionAssociations.dto.MembreCotisationStatusDto;
import gestionAssociations.dto.filter.CotisationFilter;
import gestionAssociations.entity.AssociationEntity;
import gestionAssociations.entity.CotisationEntity;
import gestionAssociations.entity.CotisationEntity.StatutCotisation;
import gestionAssociations.entity.MemberEntity;
import gestionAssociations.exception.ResourceNotFoundException;
import gestionAssociations.mapper.CotisationMapper;
import gestionAssociations.repository.AssociationRepository;
import gestionAssociations.repository.CotisationRepository;
import gestionAssociations.repository.MemberRepository;
import gestionAssociations.security.SecurityUtils;
import gestionAssociations.services.CotisationService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CotisationServiceImpl implements CotisationService {

    static final String COTISATION  = "Cotisation";
    static final String ASSOCIATION = "Association";
    static final String MEMBER      = "Member";

    CotisationRepository  cotisationRepository;
    AssociationRepository associationRepository;
    MemberRepository      memberRepository;
    CotisationMapper      cotisationMapper;
    SecurityUtils         securityUtils;
    PaiementRepository paiementRepository;
    EntityManager entityManager;

    @Override
    public CotisationDto createCotisation(CotisationDto dto) {

        securityUtils.checkAssociationAdminAccess(dto.getAssociationId());

        validatePeriode(dto);
        validateMontant(dto.getMontant());
        validatePaymentFields(dto);
        dto.setDevise(CurrencyUtils.normalize(dto.getDevise()));
        validateMoney(dto.getMontant(), dto.getDevise());
        validateMoney(dto.getMontantPenalite(), dto.getDevise());

        AssociationEntity association = getAssociationOrThrow(dto.getAssociationId());
        MemberEntity      member      = getMemberOrThrow(dto.getMemberId());

        // Prevent creating a contribution for a member from a different association
        if (!member.getAssociation().getId().equals(association.getId())) {
            throw new IllegalArgumentException(
                    "The member must belong to the same association as the contribution");
        }

        CotisationEntity entity = cotisationMapper.toEntity(dto);
        entity.setAssociation(association);
        entity.setMember(member);
        entity.setDatePaiement(null);
        entity.setReferencePaiement(null);
        if (entity.getStatut() == null) entity.setStatut(StatutCotisation.EN_ATTENTE);
        if (entity.getMontantPenalite() == null) entity.setMontantPenalite(BigDecimal.ZERO);

        CotisationEntity saved = cotisationRepository.save(entity);
        log.info("createCotisation ok - id: {}, montant: {}", saved.getId(), saved.getMontant());
        return cotisationMapper.toDto(saved);
    }

    @Override
    public CotisationDto updateCotisation(Long id, CotisationDto dto) {

        CotisationEntity existing = getCotisationForUpdate(id);

        securityUtils.checkAssociationAdminAccess(existing.getAssociation().getId());
        validateFinancialModification(existing);

        validatePaymentFields(dto);
        // Member cannot be changed after creation
        if (dto.getMemberId() != null
                && !dto.getMemberId().equals(existing.getMember().getId())) {
            throw new IllegalArgumentException("The member of a contribution cannot be changed after creation");
        }

        if (dto.getMontant() != null) {
            validateMontant(dto.getMontant());
            existing.setMontant(dto.getMontant());
        }
        if (dto.getDevise()            != null) existing.setDevise(CurrencyUtils.normalize(dto.getDevise()));
        if (dto.getStatut()            != null) existing.setStatut(dto.getStatut());
        if (dto.getPeriodeDebut() != null || dto.getPeriodeFin() != null) {
            CotisationDto merged = buildMergedDto(existing, dto);
            validatePeriode(merged);
            if (dto.getPeriodeDebut() != null) existing.setPeriodeDebut(dto.getPeriodeDebut());
            if (dto.getPeriodeFin()   != null) existing.setPeriodeFin(dto.getPeriodeFin());
        }
        if (dto.getDateEcheance()      != null) existing.setDateEcheance(dto.getDateEcheance());
        if (dto.getMontantPenalite()   != null) existing.setMontantPenalite(dto.getMontantPenalite());

        if (dto.getAssociationId() != null && !dto.getAssociationId().equals(existing.getAssociation().getId())) {
            throw new IllegalArgumentException("The contribution association cannot be changed");
        }
        validateMoney(existing.getMontant(), CurrencyUtils.normalize(existing.getDevise()));
        validateMoney(existing.getMontantPenalite(), CurrencyUtils.normalize(existing.getDevise()));

        log.info("updateCotisation ok - id: {}", id);
        return cotisationMapper.toDto(existing);
    }

    @Override
    @Transactional(readOnly = true)
    public CotisationDto getCotisationById(Long id) {

        CotisationEntity entity = getCotisationOrThrow(id);

        if (!securityUtils.isSuperAdmin()) {
            if (securityUtils.isUser()) {
                checkUserOwnsCotisation(entity);
            } else {
                checkAdminOwnsAssociation(entity.getAssociation().getId());
            }
        }

        log.info("getCotisationById ok - id: {}", id);
        return cotisationMapper.toDto(entity);
    }

    @Override
    public void deleteCotisation(Long id) {

        CotisationEntity entity = getCotisationForUpdate(id);

        securityUtils.checkAssociationAdminAccess(entity.getAssociation().getId());
        validateFinancialModification(entity);

        cotisationRepository.delete(entity);
        log.info("deleteCotisation ok - id: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CotisationDto> getCotisationsByFilters(CotisationFilter filter, Pageable pageable) {

        if (!securityUtils.isSuperAdmin()) {
            if (securityUtils.isUser()) {
                // Regular users can only see contributions linked to their own member profile
                Long currentMemberId = securityUtils.getCurrentMemberId();
                if (currentMemberId == null) {
                    return Page.empty(pageable);
                }
                filter.setMemberId(currentMemberId);
            } else {
                // Admins can only see contributions from their own associations
                Set<Long> associationIds = associationRepository
                        .findIdsByUserId(securityUtils.getCurrentUser().getId());
                if (associationIds == null || associationIds.isEmpty()) return Page.empty(pageable);
                filter.setAssociationIds(associationIds);
            }
        }

        Page<CotisationDto> page = cotisationRepository
                .findAllByFilters(filter, pageable)
                .map(cotisationMapper::toDto);

        log.info("getCotisationsByFilters ok - total: {}", page.getTotalElements());
        return page;
    }

    @Override
    @Transactional(readOnly = true)
    public List<MembreCotisationStatusDto> getSuiviCotisationsParAssociation(
            Long associationId, LocalDate debut, LocalDate fin) {

        if (!securityUtils.isSuperAdmin()) {
            checkAdminOwnsAssociation(associationId);
        }

        List<MembreCotisationStatusDto> result = memberRepository
                .findMembresAvecStatutCotisation(associationId, debut, fin)
                .stream()
                .map(row -> {
                    MemberEntity     m = (MemberEntity)     row[0];
                    CotisationEntity c = (CotisationEntity) row[1];
                    return buildMembreStatus(m, c);
                })
                .toList();

        log.info("getSuiviCotisationsParAssociation ok - associationId: {}, total: {}", associationId, result.size());
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public List<MembreCotisationStatusDto> getMembresNonCotisants(
            Long associationId, LocalDate debut, LocalDate fin) {

        if (!securityUtils.isSuperAdmin()) {
            checkAdminOwnsAssociation(associationId);
        }

        List<MembreCotisationStatusDto> result = memberRepository
                .findMembresNonCotisants(associationId, debut, fin)
                .stream()
                .map(m -> MembreCotisationStatusDto.builder()
                        .memberId(m.getId())
                        .firstName(m.getFirstName())
                        .lastName(m.getLastName())
                        .email(m.getEmail())
                        .phone(m.getPhone())
                        .aCotise(false)
                        .enRetard(true)
                        .build())
                .toList();

        log.info("getMembresNonCotisants ok - associationId: {}, total: {}", associationId, result.size());
        return result;
    }

    private MembreCotisationStatusDto buildMembreStatus(MemberEntity m, CotisationEntity c) {
        return MembreCotisationStatusDto.builder()
                .memberId(m.getId())
                .firstName(m.getFirstName())
                .lastName(m.getLastName())
                .email(m.getEmail())
                .phone(m.getPhone())
                .cotisationId(     c != null ? c.getId()               : null)
                .montant(          c != null ? c.getMontant()           : null)
                .devise(           c != null ? c.getDevise()            : null)
                .statut(           c != null ? c.getStatut()            : null)
                .periodeDebut(     c != null ? c.getPeriodeDebut()      : null)
                .periodeFin(       c != null ? c.getPeriodeFin()        : null)
                .dateEcheance(     c != null ? c.getDateEcheance()      : null)
                .datePaiement(     c != null ? c.getDatePaiement()      : null)
                .referencePaiement(c != null ? c.getReferencePaiement() : null)
                .montantPenalite(  c != null ? c.getMontantPenalite()   : null)
                .aCotise(c != null && c.getStatut() == StatutCotisation.PAYEE)
                .enRetard(isEnRetard(c))
                .build();
    }

    private boolean isEnRetard(CotisationEntity c) {
        return c == null
                || c.getStatut() == StatutCotisation.EN_RETARD
                || (c.getDateEcheance() != null
                && c.getDateEcheance().isBefore(LocalDate.now())
                && c.getStatut() != StatutCotisation.PAYEE
                && c.getStatut() != StatutCotisation.ANNULEE);
    }

    private void validatePeriode(CotisationDto dto) {
        if (dto.getPeriodeDebut() != null && dto.getPeriodeFin() != null
                && dto.getPeriodeFin().isBefore(dto.getPeriodeDebut())) {
            throw new IllegalArgumentException("End period must be after start period");
        }
    }

    private void validateMontant(BigDecimal montant) {
        if (montant == null || montant.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be strictly positive");
        }
    }

    private CotisationDto buildMergedDto(CotisationEntity existing, CotisationDto patch) {
        return CotisationDto.builder()
                .periodeDebut(patch.getPeriodeDebut() != null ? patch.getPeriodeDebut() : existing.getPeriodeDebut())
                .periodeFin(patch.getPeriodeFin()     != null ? patch.getPeriodeFin()   : existing.getPeriodeFin())
                .build();
    }

    private void checkAdminOwnsAssociation(Long associationId) {
        if (!associationRepository.existsByIdAndUserAssociationRolesUserId(
                associationId, securityUtils.getCurrentUser().getId())) {
            throw new AccessDeniedException("Access denied: you do not belong to this association");
        }
    }

    // Verifies that the contribution belongs to the member profile linked to the current user
    private void checkUserOwnsCotisation(CotisationEntity cotisation) {
        Long currentMemberId = securityUtils.getCurrentMemberId();
        if (currentMemberId == null
                || cotisation.getMember() == null
                || !cotisation.getMember().getId().equals(currentMemberId)) {
            throw new AccessDeniedException("Access denied: this contribution does not belong to you");
        }
    }

    private CotisationEntity getCotisationOrThrow(Long id) {
        return cotisationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(COTISATION, id));
    }

    private AssociationEntity getAssociationOrThrow(Long id) {
        return associationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ASSOCIATION, id));
    }

    private MemberEntity getMemberOrThrow(Long id) {
        return memberRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(MEMBER, id));
    }

    private CotisationEntity getCotisationForUpdate(Long id) {
        CotisationEntity entity = entityManager.find(CotisationEntity.class, id, LockModeType.PESSIMISTIC_WRITE);
        if (entity == null) throw new ResourceNotFoundException(COTISATION, id);
        return entity;
    }

    private void validateFinancialModification(CotisationEntity entity) {
        if (entity.getStatut() == StatutCotisation.PAYEE || paiementRepository.existsByCotisationId(entity.getId())) {
            throw new IllegalStateException("Contributions with recorded payments cannot be modified or deleted");
        }
    }

    private void validatePaymentFields(CotisationDto dto) {
        if (dto.getStatut() == StatutCotisation.PAYEE || dto.getReferencePaiement() != null) {
            throw new IllegalArgumentException("Payments must be registered through the payment service");
        }
    }

    private void validateMoney(BigDecimal amount, String currency) {
        if (amount == null) return;
        if (amount.signum() < 0 || amount.compareTo(new BigDecimal("100000000")) >= 0) {
            throw new IllegalArgumentException("Invalid contribution amount");
        }
        try {
            amount.setScale(Math.min(2, CurrencyUtils.getFractionDigits(currency)), RoundingMode.UNNECESSARY);
        } catch (ArithmeticException ex) {
            throw new IllegalArgumentException("Invalid monetary precision for " + currency, ex);
        }
    }
}
