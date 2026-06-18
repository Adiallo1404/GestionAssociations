package gestionAssociations.repository;

import com.querydsl.core.BooleanBuilder;
import gestionAssociations.dto.filter.CotisationConfigFilter;
import gestionAssociations.entity.CotisationConfigEntity;
import gestionAssociations.entity.QCotisationConfigEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
public interface CotisationConfigRepository extends JpaRepository<CotisationConfigEntity, Long>,
        QuerydslPredicateExecutor<CotisationConfigEntity> {

    Optional<CotisationConfigEntity> findByAssociationId(Long associationId);

    boolean existsByAssociationId(Long associationId);

    // Requires an active transaction — used during association cleanup/deletion
    @Transactional
    void deleteByAssociationId(Long associationId);

    /**
     * Returns a paginated list of cotisation configurations matching the given filters.
     * All filter fields are optional — only non-null values are applied as predicates.
     *
     * @param filter   the filter criteria (must not be null)
     * @param pageable pagination and sorting information
     * @return a page of matching configurations
     */
    default Page<CotisationConfigEntity> findAllByFilters(@NonNull CotisationConfigFilter filter,
                                                          @NonNull Pageable pageable) {
        BooleanBuilder builder = new BooleanBuilder();

        // Filter by payment frequency
        if (filter.getPeriodicite() != null) {
            builder.and(QCotisationConfigEntity.cotisationConfigEntity.periodicite
                    .eq(filter.getPeriodicite()));
        }

        // Filter by payment due day (1–31)
        if (filter.getJourLimitePaiement() != null) {
            builder.and(QCotisationConfigEntity.cotisationConfigEntity.jourLimitePaiement
                    .eq(filter.getJourLimitePaiement()));
        }

        return this.findAll(builder, pageable);
    }
}