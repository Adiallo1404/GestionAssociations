package gestionAssociations.services;

import gestionAssociations.dto.DocumentDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

public interface DocumentService {

    /**
     * Saves document metadata for a given association.
     * Throws an exception if the association is not found.
     *
     * @param dto the document metadata to save
     * @return the saved document
     */
    DocumentDto uploadDocument(DocumentDto dto);

    /**
     * Uploads a physical file and saves its metadata for a given association.
     * Throws an exception if the association or the uploader is not found.
     *
     * @param file the file to upload
     * @param dto  the document metadata (associationId, typeDocument, uploadeParId, memberId)
     * @return the saved document with its generated storage URL
     */
    DocumentDto uploadFile(MultipartFile file, DocumentDto dto);

    /**
     * Retrieves a document by its ID.
     * Throws an exception if no document is found for the given ID.
     *
     * @param id the ID of the document
     * @return the document found
     */
    DocumentDto getDocumentById(Long id);

    /**
     * Returns a paginated list of active documents for a given association.
     * Throws an exception if the association is not found.
     *
     * @param associationId the ID of the association
     * @param pageable      pagination and sorting information
     * @return a page of documents
     */
    Page<DocumentDto> getDocumentsByAssociation(Long associationId, Pageable pageable);

    /**
     * Deactivates a document by setting its active flag to false.
     * Throws an exception if no document is found for the given ID.
     *
     * @param id the ID of the document to deactivate
     */
    void deactivateDocument(Long id);

    /**
     * Permanently deletes a document by its ID.
     * Throws an exception if no document is found for the given ID.
     *
     * @param id the ID of the document to delete
     */
    void deleteDocument(Long id);
}