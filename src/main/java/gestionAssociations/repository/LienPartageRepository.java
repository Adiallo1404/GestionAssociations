package gestionAssociations.repository;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Predicate;
import gestionAssociations.entity.LienPartageEntity;
import gestionAssociations.entity.QLienPartageEntity;
import io.micrometer.common.lang.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface LienPartageRepository extends JpaRepository<LienPartageEntity, Long>, QuerydslPredicateExecutor<LienPartageEntity> {

    Optional<LienPartageEntity> findByToken(String token);

    List<LienPartageEntity> findByActifTrueAndDateExpirationAfter(LocalDateTime now);

    List<LienPartageEntity> findByDocumentId(Long documentId);

    List<LienPartageEntity> findByCreeParId(Long userId);

    // ✅ FIX : force le chargement de document et creePar pour éviter le lazy loading
    @Override
    @EntityGraph(attributePaths = {"document", "creePar"})
    Page<LienPartageEntity> findAll(Predicate predicate, Pageable pageable);

    default Page<LienPartageEntity> findAllByFilters(Long documentId, Long creeParId, Boolean actif, @NonNull Pageable pageable) {
        BooleanBuilder builder = new BooleanBuilder();

        if (documentId != null) {
            builder.and(QLienPartageEntity.lienPartageEntity.document.id.eq(documentId));
        }

        if (creeParId != null) {
            builder.and(QLienPartageEntity.lienPartageEntity.creePar.id.eq(creeParId));
        }

        if (actif != null) {
            builder.and(QLienPartageEntity.lienPartageEntity.actif.eq(actif));
        }

        // ✅ findAll avec Predicate passe maintenant par le @EntityGraph
        return this.findAll(builder.getValue() != null ? builder : builder.and(null), pageable);
    }
}