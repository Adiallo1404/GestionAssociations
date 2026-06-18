package gestionAssociations.repository;

import com.querydsl.core.BooleanBuilder;
import gestionAssociations.dto.filter.CotisationFilter;
import gestionAssociations.entity.CotisationEntity;
import gestionAssociations.entity.CotisationEntity.StatutCotisation;
import gestionAssociations.entity.QCotisationEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface CotisationRepository extends JpaRepository<CotisationEntity, Long>,
        QuerydslPredicateExecutor<CotisationEntity> {

    /**
     * Returns all contributions for a given association.
     *
     * @param associationId the ID of the association
     * @return list of contributions
     */
    List<CotisationEntity> findByAssociationId(Long associationId);

    /**
     * Returns all contributions for a given member.
     *
     * @param memberId the ID of the member
     * @return list of contributions
     */
    List<CotisationEntity> findByMemberId(Long memberId);

    /**
     * Returns all contributions with a given status.
     *
     * @param statut the contribution status
     * @return list of contributions
     */
    List<CotisationEntity> findByStatut(StatutCotisation statut);

    /**
     * Returns a paginated list of contributions whose due date is before the given date.
     * Used in batch processing to detect and handle overdue contributions.
     *
     * @param date     the reference date
     * @param pageable pagination information
     * @return a page of overdue contributions
     */
    Page<CotisationEntity> findByDateEcheanceBefore(LocalDate date, Pageable pageable);

    /**
     * Returns all contributions for a given member filtered by a set of statuses.
     *
     * @param memberId the ID of the member
     * @param statuts  the list of statuses to filter by
     * @return list of matching contributions
     */
    List<CotisationEntity> findByMemberIdAndStatutIn(Long memberId, List<StatutCotisation> statuts);

    /**
     * Returns all contributions for a given association filtered by a set of statuses.
     *
     * @param associationId the ID of the association
     * @param statuts       the list of statuses to filter by
     * @return list of matching contributions
     */
    List<CotisationEntity> findByAssociationIdAndStatutIn(Long associationId, List<StatutCotisation> statuts);

    /**
     * Checks whether a contribution already exists for a member on the given period.
     * Called during creation to prevent duplicate contributions for the same period.
     *
     * @param memberId the ID of the member
     * @param debut    the start date of the period
     * @param fin      the end date of the period
     * @return true if a contribution already exists, false otherwise
     */
    boolean existsByMemberIdAndPeriodeDebutAndPeriodeFin(Long memberId, LocalDate debut, LocalDate fin);

    /**
     * Returns a paginated list of contributions matching the given filter criteria.
     * All filter fields are optional — only non-null values are applied.
     *
     * @param filter   the filter criteria (must not be null)
     * @param pageable pagination and sorting information
     * @return a page of matching contributions
     */
    default Page<CotisationEntity> findAllByFilters(@NonNull CotisationFilter filter,
                                                    @NonNull Pageable pageable) {

        QCotisationEntity cotisation = QCotisationEntity.cotisationEntity;
        BooleanBuilder builder = new BooleanBuilder();

        // Filter by status
        if (filter.getStatut() != null)
            builder.and(cotisation.statut.eq(filter.getStatut()));

        // Filter by period start
        if (filter.getPeriodeDebut() != null)
            builder.and(cotisation.periodeDebut.goe(filter.getPeriodeDebut()));

        // Filter by period end
        if (filter.getPeriodeFin() != null)
            builder.and(cotisation.periodeFin.loe(filter.getPeriodeFin()));

        // Filter by due date
        if (filter.getDateEcheance() != null)
            builder.and(cotisation.dateEcheance.eq(filter.getDateEcheance()));

        // Filter by payment date range
        if (filter.getDatePaiementFrom() != null)
            builder.and(cotisation.datePaiement.goe(filter.getDatePaiementFrom()));

        if (filter.getDatePaiementTo() != null)
            builder.and(cotisation.datePaiement.loe(filter.getDatePaiementTo()));

        // Filter by amount range
        if (filter.getMontantMin() != null)
            builder.and(cotisation.montant.goe(filter.getMontantMin()));

        if (filter.getMontantMax() != null)
            builder.and(cotisation.montant.loe(filter.getMontantMax()));

        // Filter by association
        if (filter.getAssociationId() != null)
            builder.and(cotisation.association.id.eq(filter.getAssociationId()));

        // Filter by member
        if (filter.getMemberId() != null)
            builder.and(cotisation.member.id.eq(filter.getMemberId()));

        // Restricts results to the user's own associations — used for non-super-admin access control
        if (filter.getAssociationIds() != null && !filter.getAssociationIds().isEmpty())
            builder.and(cotisation.association.id.in(filter.getAssociationIds()));

        return this.findAll(builder, pageable);
    }
}