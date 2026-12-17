package gestionAssociations.repository;

import gestionAssociations.entity.PaiementEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Optional;

@Repository
public interface PaiementRepository extends JpaRepository<PaiementEntity, Long> {

    Optional<PaiementEntity> findByIdAndAssociationId(
            Long id,
            Long associationId
    );

    Page<PaiementEntity> findByAssociationId(
            Long associationId,
            Pageable pageable
    );

    Page<PaiementEntity> findByCotisationIdAndAssociationId(
            Long cotisationId,
            Long associationId,
            Pageable pageable
    );

    boolean existsByAssociationIdAndReferencePaiement(
            Long associationId,
            String referencePaiement
    );

    boolean existsByCotisationId(Long cotisationId);

    @Query("""
            SELECT COALESCE(SUM(p.montantImpute), 0)
            FROM PaiementEntity p
            WHERE p.cotisation.id = :cotisationId
            AND p.association.id = :associationId
            AND p.deviseCotisation = :currency
            """)
    BigDecimal sumMontantImpute(
            @Param("cotisationId") Long cotisationId,
            @Param("associationId") Long associationId,
            @Param("currency") String currency
    );

    @Query("""
            SELECT COALESCE(SUM(p.montantNetRecu), 0)
            FROM PaiementEntity p
            WHERE p.association.id = :associationId
            AND p.deviseReference = :currency
            """)
    BigDecimal sumMontantNetRecu(
            @Param("associationId") Long associationId,
            @Param("currency") String currency
    );

    @Query("""
            SELECT COALESCE(SUM(p.fraisTransfert), 0)
            FROM PaiementEntity p
            WHERE p.association.id = :associationId
            AND p.deviseReference = :currency
            """)
    BigDecimal sumFraisTransfert(
            @Param("associationId") Long associationId,
            @Param("currency") String currency
    );
}