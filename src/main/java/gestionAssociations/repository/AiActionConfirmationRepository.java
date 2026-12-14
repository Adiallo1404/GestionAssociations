package gestionAssociations.repository;

import gestionAssociations.entity.AiActionConfirmationEntity;
import gestionAssociations.enums.AiActionStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface AiActionConfirmationRepository
        extends JpaRepository<AiActionConfirmationEntity, Long> {

    Optional<AiActionConfirmationEntity> findByToolExecutionId(
            Long toolExecutionId);

    Optional<AiActionConfirmationEntity>
    findByIdAndToolExecutionMessageConversationUserIdAndToolExecutionMessageConversationAssociationId(
            Long id,
            Long userId,
            Long associationId);

    Page<AiActionConfirmationEntity>
    findByToolExecutionMessageConversationUserIdAndToolExecutionMessageConversationAssociationIdAndStatusOrderByCreatedAtDesc(
            Long userId,
            Long associationId,
            AiActionStatus status,
            Pageable pageable);

    List<AiActionConfirmationEntity> findByStatusAndExpiresAtLessThanEqual(
            AiActionStatus status,
            LocalDateTime expiresAt,
            Pageable pageable);

    /**
     * Locks the confirmation during the decision process.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<AiActionConfirmationEntity>
    findByIdAndStatusAndToolExecutionMessageConversationUserIdAndToolExecutionMessageConversationAssociationId(
            Long id,
            AiActionStatus status,
            Long userId,
            Long associationId);
}