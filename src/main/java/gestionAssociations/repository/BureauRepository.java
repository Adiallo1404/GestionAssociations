package gestionAssociations.repository;

import gestionAssociations.entity.BureauEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BureauRepository extends JpaRepository<BureauEntity, Long> {

    /**
     * Returns all bureau entries for a given association, including inactive ones.
     *
     * @param associationId the ID of the association
     * @return list of bureau entries
     */
    List<BureauEntity> findByAssociationId(Long associationId);

    /**
     * Returns all bureau entries held by a given member, including inactive ones.
     *
     * @param memberId the ID of the member
     * @return list of bureau entries
     */
    List<BureauEntity> findByMemberId(Long memberId);

    /**
     * Returns only the active bureau entries for a given association.
     *
     * @param associationId the ID of the association
     * @return list of active bureau entries
     */
    List<BureauEntity> findByAssociationIdAndActifTrue(Long associationId);

    /**
     * Returns only the active bureau entries held by a given member.
     *
     * @param memberId the ID of the member
     * @return list of active bureau entries
     */
    List<BureauEntity> findByMemberIdAndActifTrue(Long memberId);

    /**
     * Checks whether a member already holds an active position in a given association.
     * Used to enforce the rule that a member can only hold one active position at a time.
     *
     * @param associationId the ID of the association
     * @param memberId      the ID of the member
     * @return true if an active bureau entry exists, false otherwise
     */
    boolean existsByAssociationIdAndMemberIdAndActifTrue(Long associationId, Long memberId);

    /**
     * Returns the active bureau members of a given association with their full details.
     * Uses JOIN FETCH to avoid N+1 queries on member and association relations.
     *
     * @param associationId the ID of the association
     * @return list of active bureau entries with member and association details loaded
     */
    @Query("""
            SELECT b FROM BureauEntity b
            LEFT JOIN FETCH b.member
            LEFT JOIN FETCH b.association
            WHERE b.association.id = :associationId
            AND b.actif = true
            """)
    List<BureauEntity> findBureauActifWithDetails(@Param("associationId") Long associationId);
}