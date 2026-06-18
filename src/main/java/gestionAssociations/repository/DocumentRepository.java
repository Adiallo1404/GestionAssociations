package gestionAssociations.repository;

import com.querydsl.core.BooleanBuilder;
import gestionAssociations.entity.DocumentEntity;
import gestionAssociations.enums.TypeDocument;
import gestionAssociations.entity.QDocumentEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import lombok.NonNull;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.util.List;

@Repository
public interface DocumentRepository extends JpaRepository<DocumentEntity, Long>,
        QuerydslPredicateExecutor<DocumentEntity> {

    /**
     * Returns all active documents for a given association.
     *
     * @param associationId the ID of the association
     * @return list of active documents
     */
    List<DocumentEntity> findByAssociationIdAndActifTrue(Long associationId);

    /**
     * Returns all documents linked to a given member.
     *
     * @param memberId the ID of the member
     * @return list of documents
     */
    List<DocumentEntity> findByMemberId(Long memberId);

    /**
     * Returns a paginated list of documents matching the given filter criteria.
     * All filter fields are optional — only non-null/non-blank values are applied.
     *
     * @param nomFichier    optional file name filter (case-insensitive partial match)
     * @param typeDocument  optional document type filter
     * @param associationId optional association filter
     * @param pageable      pagination and sorting information
     * @return a page of matching documents
     */
    default Page<DocumentEntity> findAllByFilters(
            String nomFichier,
            TypeDocument typeDocument,
            Long associationId,
            @NonNull Pageable pageable) {

        QDocumentEntity doc = QDocumentEntity.documentEntity;
        BooleanBuilder builder = new BooleanBuilder();

        // Filter by file name (case-insensitive partial match)
        if (StringUtils.hasText(nomFichier)) {
            builder.and(doc.nomFichier.containsIgnoreCase(nomFichier));
        }

        // Filter by document type
        if (typeDocument != null) {
            builder.and(doc.typeDocument.eq(typeDocument));
        }

        // Filter by association
        if (associationId != null) {
            builder.and(doc.association.id.eq(associationId));
        }

        return this.findAll(builder, pageable);
    }
}