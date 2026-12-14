package gestionAssociations.repository;

import gestionAssociations.entity.AiReminderDeliveryEntity;
import gestionAssociations.enums.AiReminderDeliveryStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface AiReminderDeliveryRepository
        extends JpaRepository<AiReminderDeliveryEntity, Long> {

    Optional<AiReminderDeliveryEntity>
    findByToolExecutionIdAndMemberIdAndAssociationId(
            Long toolExecutionId,
            Long memberId,
            Long associationId
    );

    Optional<AiReminderDeliveryEntity> findByIdempotencyKey(
            UUID idempotencyKey
    );

    Page<AiReminderDeliveryEntity> findByAssociationId(
            Long associationId,
            Pageable pageable
    );

    Page<AiReminderDeliveryEntity> findByAssociationIdAndStatus(
            Long associationId,
            AiReminderDeliveryStatus status,
            Pageable pageable
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT delivery
            FROM AiReminderDeliveryEntity delivery
            WHERE delivery.id = :id
            AND delivery.associationId = :associationId
            """)
    Optional<AiReminderDeliveryEntity> findByIdForUpdate(
            @Param("id") Long id,
            @Param("associationId") Long associationId
    );
}