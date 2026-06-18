package gestionAssociations.repository;

import com.querydsl.core.BooleanBuilder;
import gestionAssociations.dto.filter.DepenseProjetFilter;
import gestionAssociations.entity.DepenseProjetEntity;
import gestionAssociations.entity.QDepenseProjetEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.query.Param;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface DepenseProjetRepository extends JpaRepository<DepenseProjetEntity, Long>,
        QuerydslPredicateExecutor<DepenseProjetEntity> {

    /**
     * Returns all expenses for a given project.
     * Use only when the full list is needed (e.g. export, total calculation).
     * Prefer findAllByFilters() with pagination for paginated display.
     *
     * @param projetId the ID of the project
     * @return list of expenses
     */
    List<DepenseProjetEntity> findByProjetId(Long projetId);

    /**
     * Returns the total amount of expenses for a given project.
     * Returns 0 if no expenses exist for the project.
     *
     * @param projetId the ID of the project
     * @return total amount, never null
     */
    @Query("SELECT COALESCE(SUM(d.montant), 0) FROM DepenseProjetEntity d WHERE d.projet.id = :projetId")
    BigDecimal sumMontantByProjetId(@Param("projetId") Long projetId);

    /**
     * Returns a paginated list of expenses matching the given filter criteria.
     * All filter fields are optional — only non-null values are applied.
     *
     * @param filter   the filter criteria (must not be null)
     * @param pageable pagination and sorting information
     * @return a page of matching expenses
     */
    default Page<DepenseProjetEntity> findAllByFilters(@NonNull DepenseProjetFilter filter,
                                                       @NonNull Pageable pageable) {

        QDepenseProjetEntity depense = QDepenseProjetEntity.depenseProjetEntity;
        BooleanBuilder builder = new BooleanBuilder();

        // Filter by project
        if (filter.getProjetId() != null) {
            builder.and(depense.projet.id.eq(filter.getProjetId()));
        }

        // Filter by minimum amount
        if (filter.getMontantMin() != null) {
            builder.and(depense.montant.goe(filter.getMontantMin()));
        }

        // Filter by maximum amount
        if (filter.getMontantMax() != null) {
            builder.and(depense.montant.loe(filter.getMontantMax()));
        }

        // Filter by expense date range
        if (filter.getDateDepenseFrom() != null) {
            builder.and(depense.dateDepense.goe(filter.getDateDepenseFrom()));
        }

        if (filter.getDateDepenseTo() != null) {
            builder.and(depense.dateDepense.loe(filter.getDateDepenseTo()));
        }

        return this.findAll(builder, pageable);
    }
}