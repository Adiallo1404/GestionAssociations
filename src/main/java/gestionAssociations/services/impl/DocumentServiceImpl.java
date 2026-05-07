package gestionAssociations.services.impl;

import gestionAssociations.dto.DocumentDto;
import gestionAssociations.entity.AssociationEntity;
import gestionAssociations.entity.DocumentEntity;
import gestionAssociations.entity.DocumentEntity.FormatFichier;
import gestionAssociations.entity.DocumentEntity.TypeDocument;
import gestionAssociations.entity.MemberEntity;
import gestionAssociations.entity.UserEntity;
import gestionAssociations.exception.ResourceNotFoundException;
import gestionAssociations.mapper.DocumentMapper;
import gestionAssociations.repository.AssociationRepository;
import gestionAssociations.repository.DocumentRepository;
import gestionAssociations.repository.MemberRepository;
import gestionAssociations.repository.UserRepository;
import gestionAssociations.security.SecurityUtils;
import gestionAssociations.services.DocumentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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
public class DocumentServiceImpl implements DocumentService {

    static final String DOCUMENT    = "Document";
    static final String ASSOCIATION = "Association";
    static final String USER        = "User";
    static final String MEMBER      = "Member";

    private final DocumentRepository    documentRepository;
    private final AssociationRepository associationRepository;
    private final UserRepository        userRepository;
    private final MemberRepository      memberRepository;
    private final DocumentMapper        documentMapper;
    private final SecurityUtils         securityUtils;

    @Value("${app.upload.dir:uploads}")
    String uploadDir;

    @Value("${app.base-url:http://localhost:8082}")
    String baseUrl;

    @Override
    public DocumentDto uploadDocument(DocumentDto documentDto) {

        // ✅ ADMIN ne peut uploader que dans ses associations
        if (!securityUtils.isSuperAdmin()) {
            checkAdminOwnsAssociation(documentDto.getAssociationId());
        }

        AssociationEntity association = associationRepository.findById(documentDto.getAssociationId())
                .orElseThrow(() -> new ResourceNotFoundException(ASSOCIATION, documentDto.getAssociationId()));

        DocumentEntity entity = documentMapper.toEntity(documentDto);
        entity.setAssociation(association);

        if (entity.getActif() == null) entity.setActif(true);
        if (entity.getNombreTelechargements() == null) entity.setNombreTelechargements(0);

        if (documentDto.getUploadeParId() != null) {
            UserEntity uploadePar = userRepository.findById(documentDto.getUploadeParId())
                    .orElseThrow(() -> new ResourceNotFoundException(USER, documentDto.getUploadeParId()));
            entity.setUploadePar(uploadePar);
        }

        if (documentDto.getMemberId() != null) {
            MemberEntity member = memberRepository.findById(documentDto.getMemberId())
                    .orElseThrow(() -> new ResourceNotFoundException(MEMBER, documentDto.getMemberId()));
            entity.setMember(member);
        }

        DocumentEntity saved = documentRepository.save(entity);
        log.info("uploadDocument end ok - id: {}", saved.getId());
        return documentMapper.toDto(saved);
    }

    @Override
    public DocumentDto uploadFile(MultipartFile file, Long associationId, String typeDocument,
                                  Long uploadeParId, Long memberId) {

        // ✅ ADMIN ne peut uploader que dans ses associations
        if (!securityUtils.isSuperAdmin()) {
            checkAdminOwnsAssociation(associationId);
        }

        AssociationEntity association = associationRepository.findById(associationId)
                .orElseThrow(() -> new ResourceNotFoundException(ASSOCIATION, associationId));

        String nomOriginal = file.getOriginalFilename();
        String extension = "";
        if (nomOriginal != null && nomOriginal.contains(".")) {
            extension = nomOriginal.substring(nomOriginal.lastIndexOf(".")).toUpperCase();
        }

        String nomFichier = UUID.randomUUID() + "_" + nomOriginal;

        try {
            Path dossier = Paths.get(uploadDir);
            if (!Files.exists(dossier)) Files.createDirectories(dossier);

            Path cheminFichier = dossier.resolve(nomFichier);
            Files.copy(file.getInputStream(), cheminFichier, StandardCopyOption.REPLACE_EXISTING);

            FormatFichier formatFichier = detecterFormat(extension);

            TypeDocument type = TypeDocument.AUTRE;
            if (typeDocument != null) {
                try { type = TypeDocument.valueOf(typeDocument); } catch (IllegalArgumentException ignored) {}
            }

            DocumentEntity entity = DocumentEntity.builder()
                    .nomFichier(nomFichier)
                    .nomOriginal(nomOriginal)
                    .urlStockage(baseUrl + "/v1/documents/download/" + nomFichier)
                    .cheminFichier(cheminFichier.toString())
                    .formatFichier(formatFichier)
                    .typeDocument(type)
                    .tailleOctets(file.getSize())
                    .actif(true)
                    .nombreTelechargements(0)
                    .association(association)
                    .build();

            if (uploadeParId != null) {
                UserEntity uploadePar = userRepository.findById(uploadeParId)
                        .orElseThrow(() -> new ResourceNotFoundException(USER, uploadeParId));
                entity.setUploadePar(uploadePar);
            }

            if (memberId != null) {
                MemberEntity member = memberRepository.findById(memberId)
                        .orElseThrow(() -> new ResourceNotFoundException(MEMBER, memberId));
                entity.setMember(member);
            }

            DocumentEntity saved = documentRepository.save(entity);
            log.info("uploadFile end ok - id: {}, fichier: {}", saved.getId(), nomFichier);
            return documentMapper.toDto(saved);

        } catch (IOException e) {
            log.error("Erreur lors de l'upload du fichier: {}", e.getMessage());
            throw new RuntimeException("Erreur lors de l'upload du fichier : " + e.getMessage());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public DocumentDto getDocumentById(Long id) {

        DocumentEntity entity = documentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(DOCUMENT, id));

        // ✅ ADMIN et USER ne voient que les documents de leurs associations
        if (!securityUtils.isSuperAdmin()) {
            checkAdminOwnsAssociation(entity.getAssociation().getId());
        }

        log.info("getDocumentById end ok - id: {}", id);
        return documentMapper.toDto(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<DocumentDto> getDocumentsByAssociation(Long associationId, Pageable pageable) {

        associationRepository.findById(associationId)
                .orElseThrow(() -> new ResourceNotFoundException(ASSOCIATION, associationId));

        // ✅ ADMIN ne peut voir que les documents de ses associations
        if (!securityUtils.isSuperAdmin()) {
            checkAdminOwnsAssociation(associationId);
        }

        Page<DocumentDto> documents = documentRepository
                .findAllByFilters(null, null, associationId, pageable)
                .map(documentMapper::toDto);

        log.info("getDocumentsByAssociation end ok - total: {}", documents.getTotalElements());
        return documents;
    }

    @Override
    public DocumentDto deactivateDocument(Long id) {

        DocumentEntity entity = documentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(DOCUMENT, id));

        // ✅ ADMIN ne peut désactiver que dans ses associations
        if (!securityUtils.isSuperAdmin()) {
            checkAdminOwnsAssociation(entity.getAssociation().getId());
        }

        entity.setActif(false);
        DocumentEntity saved = documentRepository.save(entity);
        log.info("deactivateDocument end ok - id: {}", saved.getId());
        return documentMapper.toDto(saved);
    }

    // -------------------------------------------------------------------------
    // Helper privé
    // -------------------------------------------------------------------------

    private void checkAdminOwnsAssociation(Long associationId) {
        UserEntity currentUser = securityUtils.getCurrentUser();
        boolean owns = currentUser.getUserAssociationRoles().stream()
                .anyMatch(uar -> uar.getAssociation().getId().equals(associationId));
        if (!owns) {
            throw new SecurityException("Accès refusé : vous n'appartenez pas à cette association");
        }
    }

    private FormatFichier detecterFormat(String extension) {
        return switch (extension.replace(".", "").toUpperCase()) {
            case "PDF"         -> FormatFichier.PDF;
            case "DOC", "DOCX" -> FormatFichier.WORD;
            case "XLS", "XLSX" -> FormatFichier.EXCEL;
            case "PNG"         -> FormatFichier.PNG;
            case "JPG", "JPEG" -> FormatFichier.JPG;
            default            -> FormatFichier.AUTRE;
        };
    }
}