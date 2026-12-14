package gestionAssociations.repository;

import gestionAssociations.entity.AiToolExecutionEntity;
import gestionAssociations.enums.AiToolExecutionStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AiToolExecutionRepository
        extends JpaRepository<AiToolExecutionEntity, Long> {

    List<AiToolExecutionEntity> findByMessageIdOrderByCreatedAtAscIdAsc(
            Long messageId);

    Page<AiToolExecutionEntity> findByMessageConversationIdOrderByCreatedAtDescIdDesc(
            Long conversationId,
            Pageable pageable);

    /**
     * Locks an owned tool execution for status updates.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<AiToolExecutionEntity> findByIdAndMessageConversationUserIdAndMessageConversationAssociationId(
            Long id,
            Long userId,
            Long associationId);

    Optional<AiToolExecutionEntity> findByMessageIdAndToolCallId(
            Long messageId,
            String toolCallId);

    long countByMessageConversationIdAndStatus(
            Long conversationId,
            AiToolExecutionStatus status);

    /**
     * Locks a tool execution for internal background processing.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT e FROM AiToolExecutionEntity e WHERE e.id = :id")
    Optional<AiToolExecutionEntity> findByIdForUpdate(
            @Param("id") Long id);
}