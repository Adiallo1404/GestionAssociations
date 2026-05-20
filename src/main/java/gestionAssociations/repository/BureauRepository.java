package gestionAssociations.repository;

import gestionAssociations.entity.BureauEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BureauRepository extends JpaRepository<BureauEntity, Long> {

    // Tous les bureaux d'une association
    List<BureauEntity> findByAssociationId(Long associationId);

    // Tous les bureaux d'un membre
    List<BureauEntity> findByMemberId(Long memberId);

    // Bureaux actifs d'une association
    List<BureauEntity> findByAssociationIdAndActifTrue(Long associationId);

    // Bureaux actifs d'un membre
    List<BureauEntity> findByMemberIdAndActifTrue(Long memberId);

    // Vérifier si un membre a déjà un poste actif dans une association
    boolean existsByAssociationIdAndMemberIdAndActifTrue(Long associationId, Long memberId);

    // Récupérer le bureau actif d'une association avec les détails membre
    @Query("""
        SELECT b FROM BureauEntity b
        LEFT JOIN FETCH b.member
        LEFT JOIN FETCH b.association
        WHERE b.association.id = :associationId
        AND b.actif = true
    """)
    List<BureauEntity> findBureauActifWithDetails(@Param("associationId") Long associationId);
}