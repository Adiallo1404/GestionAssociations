package gestionAssociations.repository;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Predicate;
import gestionAssociations.entity.LienPartageEntity;
import gestionAssociations.entity.QLienPartageEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface LienPartageRepository extends JpaRepository<LienPartageEntity, Long>,
        QuerydslPredicateExecutor<LienPartageEntity> {

    Optional<LienPartageEntity> findByToken(String token);

    List<LienPartageEntity> findByActifTrueAndDateExpirationAfter(LocalDateTime now);

    List<LienPartageEntity> findByDocumentId(Long documentId);

    List<LienPartageEntity> findByCreeParId(Long userId);

    /**
     * Overrides the default QueryDSL findAll to eagerly load document and creePar
     * via a JOIN FETCH — avoids N+1 queries when mapping results to DTOs.
     */
    @Override
    @EntityGraph(attributePaths = {"document", "creePar"})
    Page<LienPartageEntity> findAll(Predicate predicate, Pageable pageable);

    /**
     * Returns a paginated list of shared links matching the given filter criteria.
     * All filter fields are optional — only non-null values are applied.
     * Results are loaded with document and creePar eagerly fetched via @EntityGraph.
     *
     * @param documentId filter by document ID (optional)
     * @param creeParId  filter by creator user ID (optional)
     * @param actif      filter by active status (optional)
     * @param pageable   pagination and sorting information
     * @return a page of matching shared links
     */
    default Page<LienPartageEntity> findAllByFilters(
            Long documentId, Long creeParId, Boolean actif,
            @NonNull Pageable pageable) {

        QLienPartageEntity lien = QLienPartageEntity.lienPartageEntity;
        BooleanBuilder builder = new BooleanBuilder();

        // Filter by document
        if (documentId != null) {
            builder.and(lien.document.id.eq(documentId));
        }

        // Filter by creator
        if (creeParId != null) {
            builder.and(lien.creePar.id.eq(creeParId));
        }

        // Filter by active status
        if (actif != null) {
            builder.and(lien.actif.eq(actif));
        }

        return this.findAll(builder.getValue() != null ? builder : builder.and(null), pageable);
    }
}