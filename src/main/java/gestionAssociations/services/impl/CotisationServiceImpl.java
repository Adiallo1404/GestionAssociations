package gestionAssociations.services.impl;

import gestionAssociations.dto.CotisationDto;
import gestionAssociations.dto.filter.CotisationFilter;
import gestionAssociations.entity.AssociationEntity;
import gestionAssociations.entity.CotisationEntity;
import gestionAssociations.entity.MemberEntity;
import gestionAssociations.exception.ResourceNotFoundException;
import gestionAssociations.mapper.CotisationMapper;
import gestionAssociations.repository.AssociationRepository;
import gestionAssociations.repository.CotisationRepository;
import gestionAssociations.repository.MemberRepository;
import gestionAssociations.services.CotisationService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CotisationServiceImpl implements CotisationService {

    static final String COTISATION = "Cotisation";
    static final String ASSOCIATION = "Association";
    static final String MEMBER = "Member";

    final CotisationRepository cotisationRepository;
    final AssociationRepository associationRepository;
    final MemberRepository memberRepository;
    final CotisationMapper cotisationMapper;

    /** Création d'une cotisation */
    @Override
    public CotisationDto createCotisation(CotisationDto dto) {

        // Validations métier croisées (non couvertes par Bean Validation)
        validatePeriode(dto);
        validateMontant(dto.getMontant());

        AssociationEntity association = getAssociationOrThrow(dto.getAssociationId());
        MemberEntity      member      = getMemberOrThrow(dto.getMemberId());

        CotisationEntity entity = cotisationMapper.toEntity(dto);
        entity.setAssociation(association);
        entity.setMember(member);

        CotisationEntity saved = cotisationRepository.save(entity);
        log.info("createCotisation ok - id: {}, montant: {}", saved.getId(), saved.getMontant());

        return cotisationMapper.toDto(saved);
    }

    /** Mise à jour partielle d'une cotisation */
    @Override
    public CotisationDto updateCotisation(Long id, CotisationDto dto) {
        CotisationEntity existing = getCotisationOrThrow(id);

        // Interdire le changement de membre : une cotisation reste liée à son membre d'origine
        if (dto.getMemberId() != null
                && !dto.getMemberId().equals(existing.getMember().getId())) {
            throw new IllegalArgumentException(
                    "Le membre d'une cotisation ne peut pas être modifié après création");
        }

        // Mise à jour des champs modifiables
        if (dto.getMontant() != null) {
            validateMontant(dto.getMontant());
            existing.setMontant(dto.getMontant());
        }
        if (dto.getStatut()   != null) existing.setStatut(dto.getStatut());
        if (dto.getPeriodeDebut() != null || dto.getPeriodeFin() != null) {
            // On recalcule avec les valeurs fusionnées avant validation
            CotisationDto merged = buildMergedDto(existing, dto);
            validatePeriode(merged);
            if (dto.getPeriodeDebut() != null) existing.setPeriodeDebut(dto.getPeriodeDebut());
            if (dto.getPeriodeFin()   != null) existing.setPeriodeFin(dto.getPeriodeFin());
        }
        if (dto.getDateEcheance()      != null) existing.setDateEcheance(dto.getDateEcheance());
        if (dto.getMontantPenalite()   != null) existing.setMontantPenalite(dto.getMontantPenalite());
        if (dto.getReferencePaiement() != null) existing.setReferencePaiement(dto.getReferencePaiement());
        if (dto.getAssociationId()     != null) {
            existing.setAssociation(getAssociationOrThrow(dto.getAssociationId()));
        }

        // Pas de save() — l'entité est managée par JPA : le dirty checking fait le travail
        log.info("updateCotisation ok - id: {}", id);
        return cotisationMapper.toDto(existing);
    }

    /** Récupération par ID */
    @Override
    @Transactional(readOnly = true)
    public CotisationDto getCotisationById(Long id) {
        CotisationEntity entity = getCotisationOrThrow(id);
        log.info("getCotisationById ok - id: {}", id);
        return cotisationMapper.toDto(entity);
    }

    /** Suppression d'une cotisation */
    @Override
    public CotisationDto deleteCotisation(Long id) {
        CotisationEntity entity = getCotisationOrThrow(id);
        CotisationDto deletedDto = cotisationMapper.toDto(entity);
        cotisationRepository.delete(entity);
        log.info("deleteCotisation ok - id: {}", id);
        return deletedDto;
    }

    /** Recherche paginée avec filtres */
    @Override
    @Transactional(readOnly = true)
    public Page<CotisationDto> getCotisationsByFilters(CotisationFilter filter, Pageable pageable) {
        Page<CotisationDto> dtos = cotisationRepository
                .findAllByFilters(filter, pageable)
                .map(c -> {
                    if (c.getMember() != null) {
                        c.getMember().getFirstName();
                    }
                    return cotisationMapper.toDto(c);
                });

        log.info("getCotisationsByFilters ok - filter: {}, total: {}",
                filter, dtos.getTotalElements());
        return dtos;
    }

    // -------------------------------------------------------------------------
    // Validations métier
    // -------------------------------------------------------------------valida

    private void validatePeriode(CotisationDto dto) {
        if (dto.getPeriodeDebut() != null && dto.getPeriodeFin() != null
                && dto.getPeriodeFin().isBefore(dto.getPeriodeDebut())) {
            throw new IllegalArgumentException(
                    "La période de fin doit être postérieure à la période de début");
        }
    }

    private void validateMontant(BigDecimal montant) {
        if (montant != null && montant.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Le montant doit être strictement positif");
        }
    }

    /** Construit un DTO fusionné existing + patch pour revalider les périodes */
    private CotisationDto buildMergedDto(CotisationEntity existing, CotisationDto patch) {
        return CotisationDto.builder()
                .periodeDebut(patch.getPeriodeDebut() != null
                        ? patch.getPeriodeDebut() : existing.getPeriodeDebut())
                .periodeFin(patch.getPeriodeFin() != null
                        ? patch.getPeriodeFin() : existing.getPeriodeFin())
                .build();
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
}
