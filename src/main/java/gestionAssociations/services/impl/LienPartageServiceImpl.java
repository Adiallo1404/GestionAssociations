package gestionAssociations.services.impl;

import gestionAssociations.dto.LienPartageDto;
import gestionAssociations.entity.DocumentEntity;
import gestionAssociations.entity.LienPartageEntity;
import gestionAssociations.entity.UserEntity;
import gestionAssociations.exception.ResourceNotFoundException;
import gestionAssociations.mapper.LienPartageMapper;
import gestionAssociations.repository.AssociationRepository;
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
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    LienPartageRepository lienPartageRepository;
    DocumentRepository    documentRepository;
    UserRepository        userRepository;
    AssociationRepository associationRepository;
    LienPartageMapper     lienPartageMapper;
    SecurityUtils         securityUtils;

    @Override
    public LienPartageDto createLien(LienPartageDto dto) {

        DocumentEntity document = getDocumentOrThrow(dto.getDocumentId());

        // Non-super-admins can only create links for their own associations
        if (!securityUtils.isSuperAdmin()) {
            checkAdminOwnsAssociation(document.getAssociation().getId());
        }

        // Creator is set from the security context — never trust the DTO
        UserEntity creePar = getUserOrThrow(securityUtils.getCurrentUserId());

        LienPartageEntity entity = lienPartageMapper.toEntity(dto);
        entity.setDocument(document);
        entity.setCreePar(creePar);

        // Always generate a unique token server-side
        entity.setToken(generateUniqueToken());

        LienPartageEntity saved = lienPartageRepository.save(entity);
        log.info("createLien ok - id: {}, documentId: {}, token: {}",
                saved.getId(), document.getId(), saved.getToken());
        return lienPartageMapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public LienPartageDto getLienById(Long id) {

        LienPartageEntity entity = getLienOrThrow(id);

        // Non-super-admins can only see links from their own associations
        if (!securityUtils.isSuperAdmin()) {
            checkAdminOwnsAssociation(entity.getDocument().getAssociation().getId());
        }

        log.info("getLienById ok - id: {}", id);
        return lienPartageMapper.toDto(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public LienPartageDto getLienByToken(String token) {
        // Publicly accessible — users access documents via token
        LienPartageEntity entity = lienPartageRepository.findByToken(token)
                .orElseThrow(() -> new ResourceNotFoundException(LIEN, "token", token));
        log.info("getLienByToken ok - token: {}", token);
        return lienPartageMapper.toDto(entity);
    }

    @Override
    public void deleteLien(Long id) {

        LienPartageEntity entity = getLienOrThrow(id);

        // Non-super-admins can only delete links from their own associations
        if (!securityUtils.isSuperAdmin()) {
            checkAdminOwnsAssociation(entity.getDocument().getAssociation().getId());
        }

        lienPartageRepository.delete(entity);
        log.info("deleteLien ok - id: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<LienPartageDto> getLiensByFilters(Long documentId, Long creeParId,
                                                  Boolean actif, Pageable pageable) {

        // Admins can only see links they created
        Long filteredCreeParId = creeParId;
        if (!securityUtils.isSuperAdmin() && !securityUtils.isUser()) {
            filteredCreeParId = securityUtils.getCurrentUserId();
        }

        Page<LienPartageDto> page = lienPartageRepository
                .findAllByFilters(documentId, filteredCreeParId, actif, pageable)
                .map(lienPartageMapper::toDto);

        log.info("getLiensByFilters ok - total: {}", page.getTotalElements());
        return page;
    }

    // Generates a unique token — retries if a collision occurs (extremely rare with UUID)
    private String generateUniqueToken() {
        String token;
        do {
            token = UUID.randomUUID().toString();
        } while (lienPartageRepository.findByToken(token).isPresent());
        return token;
    }

    /**
     * Verifies that the currently authenticated user belongs to the given association.
     * Throws AccessDeniedException if the check fails — mapped to 403 by Spring Security.
     */
    private void checkAdminOwnsAssociation(Long associationId) {
        if (!associationRepository.existsByIdAndUserAssociationRolesUserId(
                associationId, securityUtils.getCurrentUser().getId())) {
            throw new AccessDeniedException("Access denied: you do not belong to this association");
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