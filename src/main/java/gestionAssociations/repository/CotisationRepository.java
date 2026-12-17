package gestionAssociations.repository;

import com.querydsl.core.BooleanBuilder;
import gestionAssociations.dto.filter.CotisationFilter;
import gestionAssociations.entity.CotisationEntity;
import gestionAssociations.entity.CotisationEntity.StatutCotisation;
import gestionAssociations.entity.QCotisationEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.query.Param;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface CotisationRepository
        extends JpaRepository<CotisationEntity, Long>,
        QuerydslPredicateExecutor<CotisationEntity> {

    // Returns all contributions for a given association.
    List<CotisationEntity> findByAssociationId(
            Long associationId
    );

    // Returns all contributions for a given member.
    List<CotisationEntity> findByMemberId(
            Long memberId
    );

    // Returns contributions matching the given status.
    List<CotisationEntity> findByStatut(
            StatutCotisation statut
    );

    // Returns overdue contributions for batch processing.
    Page<CotisationEntity> findByDateEcheanceBefore(
            LocalDate date,
            Pageable pageable
    );

    // Returns member contributions matching the given statuses.
    List<CotisationEntity> findByMemberIdAndStatutIn(
            Long memberId,
            List<StatutCotisation> statuts
    );

    // Returns association contributions matching the given statuses.
    List<CotisationEntity> findByAssociationIdAndStatutIn(
            Long associationId,
            List<StatutCotisation> statuts
    );

    // Prevents duplicate contributions for the same member and period.
    boolean existsByMemberIdAndPeriodeDebutAndPeriodeFin(
            Long memberId,
            LocalDate debut,
            LocalDate fin
    );

    // Locks the contribution during payment processing.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT c
            FROM CotisationEntity c
            WHERE c.id = :id
            AND c.association.id = :associationId
            """)
    Optional<CotisationEntity> findByIdForUpdate(
            @Param("id") Long id,
            @Param("associationId") Long associationId
    );

    // Returns paginated contributions matching the provided filters.
    default Page<CotisationEntity> findAllByFilters(
            @NonNull CotisationFilter filter,
            @NonNull Pageable pageable) {

        QCotisationEntity cotisation =
                QCotisationEntity.cotisationEntity;

        BooleanBuilder builder = new BooleanBuilder();

        // Filter by status.
        if (filter.getStatut() != null) {
            builder.and(
                    cotisation.statut.eq(filter.getStatut())
            );
        }

        // Filter by period start.
        if (filter.getPeriodeDebut() != null) {
            builder.and(
                    cotisation.periodeDebut.goe(
                            filter.getPeriodeDebut()
                    )
            );
        }

        // Filter by period end.
        if (filter.getPeriodeFin() != null) {
            builder.and(
                    cotisation.periodeFin.loe(
                            filter.getPeriodeFin()
                    )
            );
        }

        // Filter by due date.
        if (filter.getDateEcheance() != null) {
            builder.and(
                    cotisation.dateEcheance.eq(
                            filter.getDateEcheance()
                    )
            );
        }

        // Filter by payment date range.
        if (filter.getDatePaiementFrom() != null) {
            builder.and(
                    cotisation.datePaiement.goe(
                            filter.getDatePaiementFrom()
                    )
            );
        }

        if (filter.getDatePaiementTo() != null) {
            builder.and(
                    cotisation.datePaiement.loe(
                            filter.getDatePaiementTo()
                    )
            );
        }

        // Filter by amount range.
        if (filter.getMontantMin() != null) {
            builder.and(
                    cotisation.montant.goe(
                            filter.getMontantMin()
                    )
            );
        }

        if (filter.getMontantMax() != null) {
            builder.and(
                    cotisation.montant.loe(
                            filter.getMontantMax()
                    )
            );
        }

        // Filter by association.
        if (filter.getAssociationId() != null) {
            builder.and(
                    cotisation.association.id.eq(
                            filter.getAssociationId()
                    )
            );
        }

        // Filter by member.
        if (filter.getMemberId() != null) {
            builder.and(
                    cotisation.member.id.eq(
                            filter.getMemberId()
                    )
            );
        }

        // Restrict results to authorized associations.
        if (filter.getAssociationIds() != null
                && !filter.getAssociationIds().isEmpty()) {

            builder.and(
                    cotisation.association.id.in(
                            filter.getAssociationIds()
                    )
            );
        }

        return this.findAll(builder, pageable);
    }
}