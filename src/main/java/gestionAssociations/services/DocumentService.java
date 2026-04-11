package gestionAssociations.services;

import gestionAssociations.dto.DocumentDto;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

public interface DocumentService {

    DocumentDto uploadDocument(@Valid DocumentDto documentDto);

    DocumentDto uploadFile(MultipartFile file, Long associationId, String typeDocument, Long uploadeParId, Long memberId);

    DocumentDto getDocumentById(Long id);

    Page<DocumentDto> getDocumentsByAssociation(Long associationId, Pageable pageable);

    DocumentDto deactivateDocument(Long id);
}
