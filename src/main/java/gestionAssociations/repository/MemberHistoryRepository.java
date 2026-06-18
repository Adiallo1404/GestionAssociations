package gestionAssociations.repository;

import com.querydsl.core.BooleanBuilder;
import gestionAssociations.dto.filter.MemberHistoryFilter;
import gestionAssociations.entity.MemberHistoryEntity;
import gestionAssociations.entity.QMemberHistoryEntity;
import lombok.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MemberHistoryRepository extends JpaRepository<MemberHistoryEntity, Long>, QuerydslPredicateExecutor<MemberHistoryEntity> {

    // Convenience queries for lightweight lookups outside of the filter API
    List<MemberHistoryEntity> findByMemberId(Long memberId);
    List<MemberHistoryEntity> findByAssociationId(Long associationId);
    List<MemberHistoryEntity> findByMemberIdAndAssociationId(Long memberId, Long associationId);

    default Page<MemberHistoryEntity> findAllByFilters(MemberHistoryFilter filter, @NonNull Pageable pageable) {
        BooleanBuilder builder = new BooleanBuilder();

        if (filter.getMemberId() != null)
            builder.and(QMemberHistoryEntity.memberHistoryEntity.member.id.eq(filter.getMemberId()));

        if (filter.getAssociationId() != null)
            builder.and(QMemberHistoryEntity.memberHistoryEntity.association.id.eq(filter.getAssociationId()));

        if (filter.getNouveauStatut() != null)
            builder.and(QMemberHistoryEntity.memberHistoryEntity.nouveauStatut.eq(filter.getNouveauStatut()));

        if (filter.getModifieParId() != null)
            builder.and(QMemberHistoryEntity.memberHistoryEntity.modifiePar.id.eq(filter.getModifieParId()));

        if (filter.getDateChangementFrom() != null)
            builder.and(QMemberHistoryEntity.memberHistoryEntity.dateChangement.goe(filter.getDateChangementFrom()));

        if (filter.getDateChangementTo() != null)
            builder.and(QMemberHistoryEntity.memberHistoryEntity.dateChangement.loe(filter.getDateChangementTo()));

        return this.findAll(builder, pageable);
    }
}