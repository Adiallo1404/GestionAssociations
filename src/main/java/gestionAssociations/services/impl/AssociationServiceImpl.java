package gestionAssociations.services.impl;

import gestionAssociations.dto.AssociationDto;
import gestionAssociations.dto.filter.AssociationFilter;
import gestionAssociations.entity.AssociationEntity;
import gestionAssociations.exception.ResourceNotFoundException;
import gestionAssociations.mapper.AssociationMapper;
import gestionAssociations.repository.AssociationRepository;
import gestionAssociations.services.AssociationService;
import org.springframework.transaction.annotation.Transactional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AssociationServiceImpl implements AssociationService {


    static final String ASSOCIATION = "Association";

    AssociationRepository associationRepository;
    AssociationMapper associationMapper;

    @Override
    public AssociationDto createAssociation(AssociationDto associationDto) {

        /* Mapping du DTO en entité puis persistance en base */
        AssociationEntity saved = associationRepository.save(associationMapper.toEntity(associationDto));

        log.info("createAssociation end ok - id: {}, association: {}", saved.getId(), saved);

        return associationMapper.toDto(saved);
    }

    @Override
    public AssociationDto updateAssociation(Long id, AssociationDto associationDto) {

        /* Vérification de l'existence de l'association */
        associationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ASSOCIATION, id));

        /* Mise à jour : on force l'id pour éviter toute incohérence */
        associationDto.setId(id);
        AssociationEntity updated = associationRepository.save(associationMapper.toEntity(associationDto));

        log.info("updateAssociation end ok - id: {}, association: {}", updated.getId(), updated);

        return associationMapper.toDto(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public AssociationDto getAssociationById(Long id) {

        /* Récupération de l'association par son identifiant */
        AssociationDto associationDto = associationMapper.toDto(
                associationRepository.findById(id)
                        .orElseThrow(() -> new ResourceNotFoundException(ASSOCIATION, id))
        );

        log.info("getAssociationById end ok - id: {}, association: {}", associationDto.getId(), associationDto);

        return associationDto;
    }

    @Override
    public AssociationDto deleteAssociation(Long id) {

        /* Récupération de l'association avant suppression pour la retourner */
        AssociationDto deletedAssociation = getAssociationById(id);

        /* Suppression de l'entité en base */
        associationRepository.deleteById(id);

        log.info("deleteAssociation end ok - id: {}, association: {}", id, deletedAssociation);

        return deletedAssociation;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AssociationDto> getAssociationsByFilters(AssociationFilter filter, Pageable pageable) {

        /* Recherche paginée avec les filtres dynamiques QueryDSL */
        Page<AssociationDto> associations = associationRepository
                .findAllByFilters(filter, pageable)
                .map(associationMapper::toDto);

        log.info("getAssociationsByFilters end ok - filter: {}, total: {}", filter, associations.getTotalElements());

        return associations;
    }
}
