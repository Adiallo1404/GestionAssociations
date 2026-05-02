package gestionAssociations.services.impl;

import gestionAssociations.dto.CotisationConfigDto;
import gestionAssociations.entity.AssociationEntity;
import gestionAssociations.entity.CotisationConfigEntity;
import gestionAssociations.exception.ResourceNotFoundException;
import gestionAssociations.mapper.CotisationConfigMapper;
import gestionAssociations.repository.AssociationRepository;
import gestionAssociations.repository.CotisationConfigRepository;
import gestionAssociations.services.CotisationConfigService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CotisationConfigServiceImpl implements CotisationConfigService {

    static final String COTISATION_CONFIG = "CotisationConfig";
    static final String ASSOCIATION = "Association";

    final CotisationConfigRepository cotisationConfigRepository;
    final AssociationRepository associationRepository;
    final CotisationConfigMapper cotisationConfigMapper;

    @Override
    public CotisationConfigDto createConfig(CotisationConfigDto cotisationConfigDto) {

        // ✅ Vérification si une config existe déjà pour cette association
        if (cotisationConfigRepository.findByAssociationId(cotisationConfigDto.getAssociationId()).isPresent()) {
            throw new IllegalArgumentException(
                    "Une configuration existe déjà pour l'association id=" + cotisationConfigDto.getAssociationId()
            );
        }

        AssociationEntity association = associationRepository.findById(cotisationConfigDto.getAssociationId())
                .orElseThrow(() -> new ResourceNotFoundException(ASSOCIATION, cotisationConfigDto.getAssociationId()));

        CotisationConfigEntity entity = cotisationConfigMapper.toEntity(cotisationConfigDto);
        entity.setAssociation(association);

        CotisationConfigEntity saved = cotisationConfigRepository.save(entity);

        log.info("createConfig end ok - id: {}, associationId: {}", saved.getId(), saved.getAssociation().getId());

        return cotisationConfigMapper.toDto(saved);
    }

    @Override
    public CotisationConfigDto updateConfig(Long associationId, CotisationConfigDto cotisationConfigDto) {

        CotisationConfigEntity existingConfig = cotisationConfigRepository.findByAssociationId(associationId)
                .orElseThrow(() -> new ResourceNotFoundException(COTISATION_CONFIG, associationId));

        existingConfig.setMontantDefaut(cotisationConfigDto.getMontantDefaut());
        existingConfig.setPeriodicite(cotisationConfigDto.getPeriodicite());
        existingConfig.setJourLimitePaiement(cotisationConfigDto.getJourLimitePaiement());
        existingConfig.setPenaliteRetard(cotisationConfigDto.getPenaliteRetard());
        existingConfig.setDelaiRappelJours(cotisationConfigDto.getDelaiRappelJours());

        CotisationConfigEntity updated = cotisationConfigRepository.save(existingConfig);

        log.info("updateConfig end ok - id: {}, associationId: {}", updated.getId(), associationId);

        return cotisationConfigMapper.toDto(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public CotisationConfigDto getConfigByAssociation(Long associationId) {

        CotisationConfigDto cotisationConfigDto = cotisationConfigMapper.toDto(
                cotisationConfigRepository.findByAssociationId(associationId)
                        .orElseThrow(() -> new ResourceNotFoundException(COTISATION_CONFIG, associationId))
        );

        log.info("getConfigByAssociation end ok - associationId: {}", associationId);

        return cotisationConfigDto;
    }

    @Override
    public CotisationConfigDto deleteConfig(Long associationId) {

        CotisationConfigDto deletedConfig = getConfigByAssociation(associationId);

        cotisationConfigRepository.deleteByAssociationId(associationId);

        log.info("deleteConfig end ok - associationId: {}", associationId);

        return deletedConfig;
    }
}