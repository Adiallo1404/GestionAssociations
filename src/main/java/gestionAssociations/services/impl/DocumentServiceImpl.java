package gestionAssociations.services.impl;

import gestionAssociations.dto.DocumentDto;
import gestionAssociations.entity.AssociationEntity;
import gestionAssociations.entity.DocumentEntity;
import gestionAssociations.entity.MemberEntity;
import gestionAssociations.entity.UserEntity;
import gestionAssociations.enums.FormatFichier;
import gestionAssociations.enums.TypeDocument;
import gestionAssociations.exception.ResourceNotFoundException;
import gestionAssociations.mapper.DocumentMapper;
import gestionAssociations.repository.AssociationRepository;
import gestionAssociations.repository.DocumentRepository;
import gestionAssociations.repository.MemberRepository;
import gestionAssociations.repository.UserRepository;
import gestionAssociations.security.SecurityUtils;
import gestionAssociations.services.DocumentService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DocumentServiceImpl implements DocumentService {

    static final String DOCUMENT    = "Document";
    static final String ASSOCIATION = "Association";
    static final String USER        = "User";
    static final String MEMBER      = "Member";

    DocumentRepository    documentRepository;
    AssociationRepository associationRepository;
    UserRepository        userRepository;
    MemberRepository      memberRepository;
    DocumentMapper        documentMapper;
    SecurityUtils         securityUtils;

    @NonFinal
    @Value("${app.upload.dir:uploads}")
    String uploadDir;

    @NonFinal
    @Value("${app.base-url:http://localhost:8082}")
    String baseUrl;

    @Override
    public DocumentDto uploadDocument(DocumentDto dto) {

        // Only admins of the association or super admins can upload documents
        if (!securityUtils.isSuperAdmin()) {
            checkAdminOwnsAssociation(dto.getAssociationId());
        }

        AssociationEntity association = getAssociationOrThrow(dto.getAssociationId());

        DocumentEntity entity = documentMapper.toEntity(dto);
        entity.setAssociation(association);

        if (dto.getUploadeParId() != null) {
            entity.setUploadePar(getUserOrThrow(dto.getUploadeParId()));
        }

        if (dto.getMemberId() != null) {
            entity.setMember(getMemberOrThrow(dto.getMemberId()));
        }

        DocumentEntity saved = documentRepository.save(entity);
        log.info("uploadDocument ok - id: {}", saved.getId());
        return documentMapper.toDto(saved);
    }

    @Override
    public DocumentDto uploadFile(MultipartFile file, DocumentDto dto) {

        // Only admins of the association or super admins can upload files
        if (!securityUtils.isSuperAdmin()) {
            checkAdminOwnsAssociation(dto.getAssociationId());
        }

        AssociationEntity association = getAssociationOrThrow(dto.getAssociationId());

        String nomOriginal = file.getOriginalFilename();
        String extension = "";
        if (nomOriginal != null && nomOriginal.contains(".")) {
            extension = nomOriginal.substring(nomOriginal.lastIndexOf("."));
        }

        String nomFichier = UUID.randomUUID() + "_" + nomOriginal;

        try {
            Path dossier = Paths.get(uploadDir);
            if (!Files.exists(dossier)) {
                Files.createDirectories(dossier);
            }

            Path cheminFichier = dossier.resolve(nomFichier);
            Files.copy(file.getInputStream(), cheminFichier, StandardCopyOption.REPLACE_EXISTING);

            FormatFichier formatFichier = detectFormat(extension);
            TypeDocument type = dto.getTypeDocument() != null ? dto.getTypeDocument() : TypeDocument.AUTRE;

            DocumentEntity entity = DocumentEntity.builder()
                    .nomFichier(nomFichier)
                    .nomOriginal(nomOriginal)
                    .urlStockage(baseUrl + "/v1/documents/download/" + nomFichier)
                    .cheminFichier(cheminFichier.toString())
                    .formatFichier(formatFichier)
                    .typeDocument(type)
                    .tailleOctets(file.getSize())
                    .association(association)
                    .build();

            if (dto.getUploadeParId() != null) {
                entity.setUploadePar(getUserOrThrow(dto.getUploadeParId()));
            }

            if (dto.getMemberId() != null) {
                entity.setMember(getMemberOrThrow(dto.getMemberId()));
            }

            DocumentEntity saved = documentRepository.save(entity);
            log.info("uploadFile ok - id: {}, file: {}", saved.getId(), nomFichier);
            return documentMapper.toDto(saved);

        } catch (IOException e) {
            log.error("uploadFile failed - file: {}, error: {}", nomOriginal, e.getMessage());
            throw new RuntimeException("File upload failed: " + nomOriginal, e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public DocumentDto getDocumentById(Long id) {

        DocumentEntity entity = getDocumentOrThrow(id);

        // Admins and users can only view documents from their own associations
        if (!securityUtils.isSuperAdmin()) {
            checkUserBelongsToAssociation(entity.getAssociation().getId());
        }

        log.info("getDocumentById ok - id: {}", id);
        return documentMapper.toDto(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<DocumentDto> getDocumentsByAssociation(Long associationId, Pageable pageable) {

        if (!associationRepository.existsById(associationId)) {
            throw new ResourceNotFoundException(ASSOCIATION, associationId);
        }

        // Admins and users can only list documents from their own associations
        if (!securityUtils.isSuperAdmin()) {
            checkUserBelongsToAssociation(associationId);
        }

        Page<DocumentDto> result = documentRepository
                .findAllByFilters(null, null, associationId, pageable)
                .map(documentMapper::toDto);

        log.info("getDocumentsByAssociation ok - total: {}", result.getTotalElements());
        return result;
    }

    @Override
    public void deactivateDocument(Long id) {

        DocumentEntity entity = getDocumentOrThrow(id);

        // Only admins of the association or super admins can deactivate a document
        if (!securityUtils.isSuperAdmin()) {
            checkAdminOwnsAssociation(entity.getAssociation().getId());
        }

        entity.setActif(false);
        documentRepository.save(entity);
        log.info("deactivateDocument ok - id: {}", id);
    }

    @Override
    public void deleteDocument(Long id) {

        // Only super admins can permanently delete a document
        if (!securityUtils.isSuperAdmin()) {
            throw new AccessDeniedException("Access denied: only a super admin can permanently delete a document");
        }

        if (!documentRepository.existsById(id)) {
            throw new ResourceNotFoundException(DOCUMENT, id);
        }

        documentRepository.deleteById(id);
        log.info("deleteDocument ok - id: {}", id);
    }

    // Private helpers

    private void checkAdminOwnsAssociation(Long associationId) {
        if (!belongsToAssociation(associationId)) {
            throw new AccessDeniedException("Access denied: you do not belong to this association");
        }
    }

    private void checkUserBelongsToAssociation(Long associationId) {
        if (!belongsToAssociation(associationId)) {
            throw new AccessDeniedException("Access denied: you do not belong to this association");
        }
    }

    private boolean belongsToAssociation(Long associationId) {
        return associationRepository.existsByIdAndUserAssociationRolesUserId(
                associationId, securityUtils.getCurrentUser().getId());
    }

    private FormatFichier detectFormat(String extension) {
        return switch (extension.replace(".", "").toUpperCase()) {
            case "PDF"         -> FormatFichier.PDF;
            case "DOC", "DOCX" -> FormatFichier.WORD;
            case "XLS", "XLSX" -> FormatFichier.EXCEL;
            case "PNG"         -> FormatFichier.PNG;
            case "JPG", "JPEG" -> FormatFichier.JPG;
            default            -> FormatFichier.AUTRE;
        };
    }

    private DocumentEntity getDocumentOrThrow(Long id) {
        return documentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(DOCUMENT, id));
    }

    private AssociationEntity getAssociationOrThrow(Long id) {
        return associationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ASSOCIATION, id));
    }

    private UserEntity getUserOrThrow(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(USER, id));
    }

    private MemberEntity getMemberOrThrow(Long id) {
        return memberRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(MEMBER, id));
    }
}