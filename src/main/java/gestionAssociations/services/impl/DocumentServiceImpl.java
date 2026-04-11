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
import gestionAssociations.services.DocumentService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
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

    private final DocumentRepository documentRepository;
    private final AssociationRepository associationRepository;
    private final UserRepository userRepository;
    private final MemberRepository memberRepository;
    private final DocumentMapper documentMapper;

    @Value("${app.upload.dir:uploads}")
    String uploadDir;

    @Value("${app.base-url:http://localhost:8082}")
    String baseUrl;

    @Override
    public DocumentDto uploadDocument(DocumentDto documentDto) {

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
    public DocumentDto uploadFile(MultipartFile file, Long associationId, String typeDocument, Long uploadeParId, Long memberId) {

        /* Vérification association */
        AssociationEntity association = associationRepository.findById(associationId)
                .orElseThrow(() -> new ResourceNotFoundException(ASSOCIATION, associationId));

        /* Nom original et extension */
        String nomOriginal = file.getOriginalFilename();
        String extension = "";
        if (nomOriginal != null && nomOriginal.contains(".")) {
            extension = nomOriginal.substring(nomOriginal.lastIndexOf(".")).toUpperCase();
        }

        /* Nom unique pour éviter les collisions */
        String nomFichier = UUID.randomUUID() + "_" + nomOriginal;

        /* Création du dossier si nécessaire */
        try {
            Path dossier = Paths.get(uploadDir);
            if (!Files.exists(dossier)) {
                Files.createDirectories(dossier);
            }

            /* Sauvegarde physique du fichier */
            Path cheminFichier = dossier.resolve(nomFichier);
            Files.copy(file.getInputStream(), cheminFichier, StandardCopyOption.REPLACE_EXISTING);

            /* Détermination du format */
            FormatFichier formatFichier = detecterFormat(extension);

            /* Détermination du type */
            TypeDocument type = TypeDocument.AUTRE;
            if (typeDocument != null) {
                try { type = TypeDocument.valueOf(typeDocument); } catch (IllegalArgumentException ignored) {}
            }

            /* Construction de l'entité */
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

            /* Rattachement optionnel utilisateur */
            if (uploadeParId != null) {
                UserEntity uploadePar = userRepository.findById(uploadeParId)
                        .orElseThrow(() -> new ResourceNotFoundException(USER, uploadeParId));
                entity.setUploadePar(uploadePar);
            }

            /* Rattachement optionnel membre */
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
        DocumentDto documentDto = documentMapper.toDto(
                documentRepository.findById(id)
                        .orElseThrow(() -> new ResourceNotFoundException(DOCUMENT, id))
        );
        log.info("getDocumentById end ok - id: {}", id);
        return documentDto;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<DocumentDto> getDocumentsByAssociation(Long associationId, Pageable pageable) {
        associationRepository.findById(associationId)
                .orElseThrow(() -> new ResourceNotFoundException(ASSOCIATION, associationId));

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

        entity.setActif(false);
        DocumentEntity saved = documentRepository.save(entity);
        log.info("deactivateDocument end ok - id: {}", saved.getId());
        return documentMapper.toDto(saved);
    }

    /* Détecte le format depuis l'extension */
    private FormatFichier detecterFormat(String extension) {
        return switch (extension.replace(".", "").toUpperCase()) {
            case "PDF"  -> FormatFichier.PDF;
            case "DOC", "DOCX" -> FormatFichier.WORD;
            case "XLS", "XLSX" -> FormatFichier.EXCEL;
            case "PNG"  -> FormatFichier.PNG;
            case "JPG", "JPEG" -> FormatFichier.JPG;
            default     -> FormatFichier.AUTRE;
        };
    }
}