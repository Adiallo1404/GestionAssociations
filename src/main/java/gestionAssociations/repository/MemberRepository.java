package gestionAssociations.repository;

import com.querydsl.core.BooleanBuilder;
import gestionAssociations.dto.filter.MemberFilter;
import gestionAssociations.entity.MemberEntity;
import gestionAssociations.entity.QMemberEntity;
import lombok.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface MemberRepository extends JpaRepository<MemberEntity, Long>, QuerydslPredicateExecutor<MemberEntity> {

    List<MemberEntity> findByActiveTrue();
    List<MemberEntity> findByAssociationId(Long associationId);
    Optional<MemberEntity> findByEmail(String email);
    List<MemberEntity> findByAssociationIdAndActiveTrue(Long associationId);

    @Query("SELECT m FROM MemberEntity m LEFT JOIN FETCH m.association WHERE m.id = :id")
    Optional<MemberEntity> findByIdWithAssociation(@Param("id") Long id);

    // ✅ NOUVEAU — Membres sans cotisation PAYEE sur une période donnée
    @Query("""
        SELECT m FROM MemberEntity m
        WHERE m.association.id = :associationId
        AND m.active = true
        AND m.id NOT IN (
            SELECT c.member.id FROM CotisationEntity c
            WHERE c.association.id = :associationId
            AND c.statut = 'PAYEE'
            AND c.periodeDebut >= :debut
            AND c.periodeFin <= :fin
        )
    """)
    List<MemberEntity> findMembresNonCotisants(
            @Param("associationId") Long associationId,
            @Param("debut") LocalDate debut,
            @Param("fin") LocalDate fin
    );

    // ✅ NOUVEAU — Tous les membres avec leur cotisation sur une période (null si aucune)
    @Query("""
        SELECT m, c FROM MemberEntity m
        LEFT JOIN CotisationEntity c
            ON c.member.id = m.id
            AND c.association.id = :associationId
            AND c.periodeDebut >= :debut
            AND c.periodeFin <= :fin
        WHERE m.association.id = :associationId
        AND m.active = true
        ORDER BY m.lastName, m.firstName
    """)
    List<Object[]> findMembresAvecStatutCotisation(
            @Param("associationId") Long associationId,
            @Param("debut") LocalDate debut,
            @Param("fin") LocalDate fin
    );

    default Page<MemberEntity> findAllByFilters(MemberFilter filter, @NonNull Pageable pageable) {
        BooleanBuilder builder = new BooleanBuilder();

        if (filter.getFirstName() != null && !filter.getFirstName().isBlank())
            builder.and(QMemberEntity.memberEntity.firstName.containsIgnoreCase(filter.getFirstName()));

        if (filter.getLastName() != null && !filter.getLastName().isBlank())
            builder.and(QMemberEntity.memberEntity.lastName.containsIgnoreCase(filter.getLastName()));

        if (filter.getEmail() != null && !filter.getEmail().isBlank())
            builder.and(QMemberEntity.memberEntity.email.containsIgnoreCase(filter.getEmail()));

        if (filter.getPhone() != null && !filter.getPhone().isBlank())
            builder.and(QMemberEntity.memberEntity.phone.eq(filter.getPhone()));

        if (filter.getActive() != null)
            builder.and(QMemberEntity.memberEntity.active.eq(filter.getActive()));

        if (filter.getAssociationId() != null)
            builder.and(QMemberEntity.memberEntity.association.id.eq(filter.getAssociationId()));

        if (filter.getMembershipDate() != null)
            builder.and(QMemberEntity.memberEntity.membershipDate.eq(filter.getMembershipDate()));

        if (filter.getAssociationIds() != null && !filter.getAssociationIds().isEmpty()) {
            builder.and(QMemberEntity.memberEntity.association.id.in(filter.getAssociationIds()));
        }

        return this.findAll(builder, pageable);
    }
}