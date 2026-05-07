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
import gestionAssociations.security.SecurityUtils;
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
    final SecurityUtils         securityUtils; // ✅ AJOUTÉ

    @Override
    public LienPartageDto createLien(LienPartageDto dto) {

        if (dto.getDocumentId() == null) {
            throw new IllegalArgumentException("DocumentId is required");
        }

        DocumentEntity document = getDocumentOrThrow(dto.getDocumentId());

        // ✅ ADMIN ne peut créer un lien que pour ses associations
        if (!securityUtils.isSuperAdmin()) {
            checkAdminOwnsAssociation(document.getAssociation().getId());
        }

        UserEntity creePar = dto.getCreeParId() != null ? getUserOrThrow(dto.getCreeParId()) : null;

        LienPartageEntity entity = lienPartageMapper.toEntity(dto);
        entity.setDocument(document);
        entity.setCreePar(creePar);

        // ✅ Auto-génération du token si non fourni
        if (entity.getToken() == null || entity.getToken().isBlank()) {
            entity.setToken(UUID.randomUUID().toString());
        } else {
            Optional<LienPartageEntity> exist = lienPartageRepository.findByToken(entity.getToken());
            if (exist.isPresent()) {
                throw new IllegalArgumentException("Token already exists");
            }
        }

        LienPartageEntity saved = lienPartageRepository.save(entity);
        log.info("createLien ok - id: {}, documentId: {}, token: {}",
                saved.getId(), document.getId(), saved.getToken());
        return lienPartageMapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public LienPartageDto getLienById(Long id) {

        LienPartageEntity entity = getLienOrThrow(id);

        // ✅ ADMIN ne voit que les liens de ses associations
        if (!securityUtils.isSuperAdmin()) {
            checkAdminOwnsAssociation(entity.getDocument().getAssociation().getId());
        }

        log.info("getLienById ok - id: {}", id);
        return lienPartageMapper.toDto(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public LienPartageDto getLienByToken(String token) {
        // ✅ Accessible à tous (USER accède via token)
        LienPartageEntity entity = lienPartageRepository.findByToken(token)
                .orElseThrow(() -> new ResourceNotFoundException(LIEN, "token", token));
        log.info("getLienByToken ok - token: {}", token);
        return lienPartageMapper.toDto(entity);
    }

    @Override
    public LienPartageDto deleteLien(Long id) {

        LienPartageEntity entity = getLienOrThrow(id);

        // ✅ ADMIN ne peut supprimer que ses liens
        if (!securityUtils.isSuperAdmin()) {
            checkAdminOwnsAssociation(entity.getDocument().getAssociation().getId());
        }

        LienPartageDto deletedDto = lienPartageMapper.toDto(entity);
        lienPartageRepository.delete(entity);
        log.info("deleteLien ok - id: {}", id);
        return deletedDto;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<LienPartageDto> getLiensByFilters(Long documentId, Long creeParId,
                                                  Boolean actif, Pageable pageable) {
        // ✅ ADMIN ne voit que les liens de ses associations (filtrage via creeParId)
        Long filteredCreeParId = creeParId;
        if (!securityUtils.isSuperAdmin() && !securityUtils.isUser()) {
            filteredCreeParId = securityUtils.getCurrentUserId();
        }

        Page<LienPartageEntity> entities = lienPartageRepository
                .findAllByFilters(documentId, filteredCreeParId, actif, pageable);

        log.info("getLiensByFilters ok - total: {}", entities.getTotalElements());
        return entities.map(lienPartageMapper::toDto);
    }

    // -------------------------------------------------------------------------
    // Helpers privés
    // -------------------------------------------------------------------------

    private void checkAdminOwnsAssociation(Long associationId) {
        UserEntity currentUser = securityUtils.getCurrentUser();
        boolean owns = currentUser.getUserAssociationRoles().stream()
                .anyMatch(uar -> uar.getAssociation().getId().equals(associationId));
        if (!owns) {
            throw new SecurityException("Accès refusé : vous n'appartenez pas à cette association");
        }
    }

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