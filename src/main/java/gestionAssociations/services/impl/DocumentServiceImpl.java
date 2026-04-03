package gestionAssociations.services.impl;

import gestionAssociations.dto.DocumentDto;
import gestionAssociations.entity.AssociationEntity;
import gestionAssociations.entity.DocumentEntity;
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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    final DocumentRepository documentRepository;
    final AssociationRepository associationRepository;
    final UserRepository userRepository;
    final MemberRepository memberRepository;
    final DocumentMapper documentMapper;

    @Override
    public DocumentDto uploadDocument(DocumentDto documentDto) {

        /* Résolution de l'association obligatoire */
        AssociationEntity association = associationRepository.findById(documentDto.getAssociationId())
                .orElseThrow(() -> new ResourceNotFoundException(ASSOCIATION, documentDto.getAssociationId()));

        /* Mapping du DTO en entité et rattachement de l'association */
        DocumentEntity entity = documentMapper.toEntity(documentDto);
        entity.setAssociation(association);

        if (entity.getActif() == null) entity.setActif(true);
        if (entity.getNombreTelechargements() == null) entity.setNombreTelechargements(0);

        /* Rattachement optionnel de l'utilisateur uploadeur */
        if (documentDto.getUploadeParId() != null) {
            UserEntity uploadePar = userRepository.findById(documentDto.getUploadeParId())
                    .orElseThrow(() -> new ResourceNotFoundException(USER, documentDto.getUploadeParId()));
            entity.setUploadePar(uploadePar);
        }

        /* Rattachement optionnel du membre concerné */
        if (documentDto.getMemberId() != null) {
            MemberEntity member = memberRepository.findById(documentDto.getMemberId())
                    .orElseThrow(() -> new ResourceNotFoundException(MEMBER, documentDto.getMemberId()));
            entity.setMember(member);
        }

        DocumentEntity saved = documentRepository.save(entity);

        log.info("uploadDocument end ok - id: {}, associationId: {}", saved.getId(), saved.getAssociation().getId());

        return documentMapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public DocumentDto getDocumentById(Long id) {

        /* Récupération du document par son identifiant */
        DocumentDto documentDto = documentMapper.toDto(
                documentRepository.findById(id)
                        .orElseThrow(() -> new ResourceNotFoundException(DOCUMENT, id))
        );

        log.info("getDocumentById end ok - id: {}, document: {}", documentDto.getId(), documentDto);

        return documentDto;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<DocumentDto> getDocumentsByAssociation(Long associationId, Pageable pageable) {

        /* Vérification de l'existence de l'association */
        associationRepository.findById(associationId)
                .orElseThrow(() -> new ResourceNotFoundException(ASSOCIATION, associationId));

        /* Récupération paginée des documents actifs liés à l'association */
        Page<DocumentDto> documents = documentRepository
                .findAllByFilters(null, null, associationId, pageable)
                .map(documentMapper::toDto);

        log.info("getDocumentsByAssociation end ok - associationId: {}, total: {}", associationId, documents.getTotalElements());

        return documents;
    }

    @Override
    public DocumentDto deactivateDocument(Long id) {

        /* Récupération du document à désactiver */
        DocumentEntity entity = documentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(DOCUMENT, id));

        /* Désactivation logique — le document reste en base */
        entity.setActif(false);

        DocumentEntity saved = documentRepository.save(entity);

        log.info("deactivateDocument end ok - id: {}, document: {}", saved.getId(), saved);

        return documentMapper.toDto(saved);
    }
}
