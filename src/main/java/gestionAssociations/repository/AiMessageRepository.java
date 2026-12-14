package gestionAssociations.repository;

import gestionAssociations.entity.AiMessageEntity;
import gestionAssociations.enums.AiMessageRole;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface AiMessageRepository
        extends JpaRepository<AiMessageEntity, Long> {

    Page<AiMessageEntity> findByConversationIdAndConversationUserIdAndConversationAssociationIdOrderByCreatedAtAscIdAsc(
            Long conversationId,
            Long userId,
            Long associationId,
            Pageable pageable);

    /**
     * Returns recent messages used to build the agent's context.
     */
    List<AiMessageEntity> findByConversationIdAndConversationUserIdAndConversationAssociationIdOrderByCreatedAtDescIdDesc(
            Long conversationId,
            Long userId,
            Long associationId,
            Pageable pageable);

    Optional<AiMessageEntity> findByIdAndConversationIdAndConversationUserIdAndConversationAssociationId(
            Long id,
            Long conversationId,
            Long userId,
            Long associationId);

    long countByConversationIdAndConversationUserIdAndConversationAssociationId(
            Long conversationId,
            Long userId,
            Long associationId);

    Optional<AiMessageEntity> findFirstByConversationIdAndConversationUserIdAndConversationAssociationIdAndRoleOrderByCreatedAtDescIdDesc(
            Long conversationId,
            Long userId,
            Long associationId,
            AiMessageRole role);

    /**
     * Returns paginated messages matching the specified roles.
     */
    Page<AiMessageEntity> findByConversationIdAndConversationUserIdAndConversationAssociationIdAndRoleInOrderByCreatedAtAscIdAsc(
            Long conversationId,
            Long userId,
            Long associationId,
            Collection<AiMessageRole> roles,
            Pageable pageable);

    /**
     * Returns recent messages matching the specified roles.
     */
    List<AiMessageEntity> findByConversationIdAndConversationUserIdAndConversationAssociationIdAndRoleInOrderByCreatedAtDescIdDesc(
            Long conversationId,
            Long userId,
            Long associationId,
            Collection<AiMessageRole> roles,
            Pageable pageable);
}