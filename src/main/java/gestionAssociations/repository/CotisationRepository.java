package gestionAssociations.repository;

import com.querydsl.core.BooleanBuilder;
import gestionAssociations.dto.filter.CotisationFilter;
import gestionAssociations.entity.CotisationEntity;
import gestionAssociations.entity.CotisationEntity.StatutCotisation;
import gestionAssociations.entity.QCotisationEntity;
import io.micrometer.common.lang.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface CotisationRepository extends JpaRepository<CotisationEntity, Long>, QuerydslPredicateExecutor<CotisationEntity> {

    List<CotisationEntity> findByAssociationId(Long associationId);
    List<CotisationEntity> findByMemberId(Long memberId);
    List<CotisationEntity> findByStatut(StatutCotisation statut);
    List<CotisationEntity> findByDateEcheanceBefore(LocalDate date);
    List<CotisationEntity> findByMemberIdAndStatutIn(Long memberId, List<StatutCotisation> statuts);

    List<CotisationEntity> findByAssociationIdAndStatutIn(Long associationId, List<StatutCotisation> statuts);

    boolean existsByMemberIdAndPeriodeDebutAndPeriodeFin(Long memberId, LocalDate debut, LocalDate fin);

    default Page<CotisationEntity> findAllByFilters(CotisationFilter filter, @NonNull Pageable pageable) {

        BooleanBuilder builder = new BooleanBuilder();

        if (filter.getStatut() != null)
            builder.and(QCotisationEntity.cotisationEntity.statut.eq(filter.getStatut()));

        if (filter.getPeriodeDebut() != null)
            builder.and(QCotisationEntity.cotisationEntity.periodeDebut.goe(filter.getPeriodeDebut()));

        if (filter.getPeriodeFin() != null)
            builder.and(QCotisationEntity.cotisationEntity.periodeFin.loe(filter.getPeriodeFin()));

        if (filter.getDateEcheance() != null)
            builder.and(QCotisationEntity.cotisationEntity.dateEcheance.eq(filter.getDateEcheance()));

        if (filter.getDatePaiement() != null)
            builder.and(QCotisationEntity.cotisationEntity.datePaiement.eq(filter.getDatePaiement()));

        if (filter.getMontantMin() != null)
            builder.and(QCotisationEntity.cotisationEntity.montant.goe(filter.getMontantMin()));

        if (filter.getMontantMax() != null)
            builder.and(QCotisationEntity.cotisationEntity.montant.loe(filter.getMontantMax()));

        if (filter.getAssociationId() != null)
            builder.and(QCotisationEntity.cotisationEntity.association.id.eq(filter.getAssociationId()));

        if (filter.getMemberId() != null)
            builder.and(QCotisationEntity.cotisationEntity.member.id.eq(filter.getMemberId()));

        // ✅ Filtre par liste d'associations — ADMIN ne voit que ses associations
        if (filter.getAssociationIds() != null && !filter.getAssociationIds().isEmpty()) {
            builder.and(QCotisationEntity.cotisationEntity.association.id.in(filter.getAssociationIds()));
        }

        return this.findAll(builder, pageable);
    }
}