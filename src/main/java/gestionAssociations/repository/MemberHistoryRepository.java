package gestionAssociations.repository;

import gestionAssociations.entity.MemberHistoryEntity;
import gestionAssociations.entity.QMemberHistoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;
import lombok.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.querydsl.core.BooleanBuilder;
import java.util.List;

@Repository
public interface MemberHistoryRepository extends JpaRepository<MemberHistoryEntity, Long>, QuerydslPredicateExecutor<MemberHistoryEntity> {

    List<MemberHistoryEntity> findByMemberId(Long memberId);

    List<MemberHistoryEntity> findByAssociationId(Long associationId);

    List<MemberHistoryEntity> findByMemberIdAndAssociationId(Long memberId, Long associationId);

    default Page<MemberHistoryEntity> findAllByFilters(Long memberId, Long associationId, MemberHistoryEntity.StatutMembre nouveauStatut, Long modifieParId, @NonNull Pageable pageable) {
        BooleanBuilder builder = new BooleanBuilder();

        if (memberId != null) {
            builder.and(QMemberHistoryEntity.memberHistoryEntity.member.id.eq(memberId));
        }

        if (associationId != null) {
            builder.and(QMemberHistoryEntity.memberHistoryEntity.association.id.eq(associationId));
        }

        if (nouveauStatut != null) {
            builder.and(QMemberHistoryEntity.memberHistoryEntity.nouveauStatut.eq(nouveauStatut));
        }

        if (modifieParId != null) {
            builder.and(QMemberHistoryEntity.memberHistoryEntity.modifiePar.id.eq(modifieParId));
        }

        return this.findAll(builder, pageable);
    }
}
