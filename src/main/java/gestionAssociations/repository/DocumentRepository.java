package gestionAssociations.repository;

import com.querydsl.core.BooleanBuilder;
import gestionAssociations.entity.DocumentEntity;
import gestionAssociations.entity.DocumentEntity.TypeDocument;
import gestionAssociations.entity.QDocumentEntity;
import io.micrometer.common.lang.NonNull;
import io.micrometer.common.util.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

import static org.apache.commons.lang3.StringUtils.lowerCase;

@Repository
public interface DocumentRepository extends JpaRepository<DocumentEntity, Long>, QuerydslPredicateExecutor<DocumentEntity> {

    List<DocumentEntity> findByAssociationIdAndActifTrue(Long associationId);

    List<DocumentEntity> findByMemberId(Long memberId);

    default Page<DocumentEntity> findAllByFilters(String nomFichier, TypeDocument typeDocument, Long associationId, @NonNull Pageable pageable) {
        BooleanBuilder builder = new BooleanBuilder();

        if (StringUtils.isNotEmpty(nomFichier)) {
            builder.and(QDocumentEntity.documentEntity.nomFichier.containsIgnoreCase(lowerCase(nomFichier)));
        }

        if (typeDocument != null) {
            builder.and(QDocumentEntity.documentEntity.typeDocument.eq(typeDocument));
        }

        if (associationId != null) {
            builder.and(QDocumentEntity.documentEntity.association.id.eq(associationId));
        }

        return this.findAll(builder, pageable);
    }
}