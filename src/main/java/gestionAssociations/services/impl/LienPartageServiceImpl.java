package gestionAssociations.services.impl;

import gestionAssociations.dto.LienPartageDto;
import gestionAssociations.entity.DocumentEntity;
import gestionAssociations.entity.LienPartageEntity;
import gestionAssociations.entity.UserEntity;
import gestionAssociations.exception.ResourceNotFoundException;
import gestionAssociations.mapper.LienPartageMapper;
import gestionAssociations.repository.DocumentRepository;
import gestionAssociations.repository.LienPartageRepository;
import gestionAssociations.repository.UserRepository;
import gestionAssociations.services.LienPartageService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class LienPartageServiceImpl implements LienPartageService {

    static final String LIEN     = "LienPartage";
    static final String DOCUMENT = "Document";
    static final String USER     = "User";

    final LienPartageRepository lienPartageRepository;
    final DocumentRepository    documentRepository;
    final UserRepository        userRepository;
    final LienPartageMapper     lienPartageMapper;

    /* Création d'un lien de partage */
    @Override
    public LienPartageDto createLien(LienPartageDto dto) {

        if (dto.getDocumentId() == null) {
            throw new IllegalArgumentException("DocumentId is required");
        }

        DocumentEntity document = getDocumentOrThrow(dto.getDocumentId());
        UserEntity creePar = dto.getCreeParId() != null ? getUserOrThrow(dto.getCreeParId()) : null;

        // Mapping
        LienPartageEntity entity = lienPartageMapper.toEntity(dto);
        entity.setDocument(document);
        entity.setCreePar(creePar);

        // ✅ Auto-génération du token si non fourni, sinon vérification unicité
        if (entity.getToken() == null || entity.getToken().isBlank()) {
            entity.setToken(UUID.randomUUID().toString());
        } else {
            Optional<LienPartageEntity> exist = lienPartageRepository.findByToken(entity.getToken());
            if (exist.isPresent()) {
                throw new IllegalArgumentException("Token already exists");
            }
        }

        LienPartageEntity saved = lienPartageRepository.save(entity);

        log.info("createLien ok - id: {}, documentId: {}, token: {}", saved.getId(), document.getId(), saved.getToken());

        return lienPartageMapper.toDto(saved);
    }

    /* Récupération par id */
    @Override
    @Transactional(readOnly = true)
    public LienPartageDto getLienById(Long id) {
        LienPartageEntity entity = getLienOrThrow(id);
        log.info("getLienById ok - id: {}", id);
        return lienPartageMapper.toDto(entity);
    }

    /* Récupération par token */
    @Override
    @Transactional(readOnly = true)
    public LienPartageDto getLienByToken(String token) {
        LienPartageEntity entity = lienPartageRepository.findByToken(token)
                .orElseThrow(() -> new ResourceNotFoundException(LIEN, "token", token));
        log.info("getLienByToken ok - token: {}", token);
        return lienPartageMapper.toDto(entity);
    }

    /* Suppression */
    @Override
    public LienPartageDto deleteLien(Long id) {
        LienPartageEntity entity = getLienOrThrow(id);
        LienPartageDto deletedDto = lienPartageMapper.toDto(entity);
        lienPartageRepository.delete(entity);
        log.info("deleteLien ok - id: {}", id);
        return deletedDto;
    }

    /* Recherche paginée avec filtres */
    @Override
    @Transactional(readOnly = true)
    public Page<LienPartageDto> getLiensByFilters(Long documentId, Long creeParId, Boolean actif, Pageable pageable) {
        Page<LienPartageEntity> entities = lienPartageRepository.findAllByFilters(documentId, creeParId, actif, pageable);
        log.info("getLiensByFilters ok - documentId: {}, creeParId: {}, actif: {}, total: {}",
                documentId, creeParId, actif, entities.getTotalElements());
        return entities.map(lienPartageMapper::toDto);
    }

    /* helpers privés */

    private LienPartageEntity getLienOrThrow(Long id) {
        return lienPartageRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(LIEN, id));
    }

    private DocumentEntity getDocumentOrThrow(Long id) {
        return documentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(DOCUMENT, id));
    }

    private UserEntity getUserOrThrow(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(USER, id));
    }
}