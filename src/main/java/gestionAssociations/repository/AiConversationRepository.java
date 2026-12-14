package gestionAssociations.repository;

import com.querydsl.core.BooleanBuilder;
import gestionAssociations.dto.filter.AiConversationFilter;
import gestionAssociations.entity.AiConversationEntity;
import gestionAssociations.entity.QAiConversationEntity;
import gestionAssociations.enums.AiConversationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AiConversationRepository
        extends JpaRepository<AiConversationEntity, Long>,
        QuerydslPredicateExecutor<AiConversationEntity> {

    Optional<AiConversationEntity> findByIdAndUserIdAndAssociationId(
            Long id, Long userId, Long associationId);

    boolean existsByIdAndUserIdAndAssociationId(
            Long id, Long userId, Long associationId);

    long countByUserIdAndAssociationIdAndStatus(
            Long userId, Long associationId,
            AiConversationStatus status);

    /**
     * Returns paginated conversations matching the filter criteria
     * within the authenticated user's association scope.
     */
    default Page<AiConversationEntity> findAllByFilters(
            @NonNull AiConversationFilter filter,
            @NonNull Long userId,
            @NonNull Long associationId,
            @NonNull Pageable pageable) {

        QAiConversationEntity conversation =
                QAiConversationEntity.aiConversationEntity;

        BooleanBuilder builder = new BooleanBuilder();

        // Restrict results to the user's association scope
        builder.and(conversation.user.id.eq(userId));
        builder.and(conversation.association.id.eq(associationId));

        // Filter by title
        if (filter.getTitle() != null && !filter.getTitle().isBlank()) {
            builder.and(conversation.title.containsIgnoreCase(filter.getTitle()));
        }

        // Filter by status
        if (filter.getStatus() != null) {
            builder.and(conversation.status.eq(filter.getStatus()));
        }

        // Filter by creation date range
        if (filter.getCreatedAtFrom() != null) {
            builder.and(conversation.createdAt.goe(filter.getCreatedAtFrom()));
        }

        if (filter.getCreatedAtTo() != null) {
            builder.and(conversation.createdAt.loe(filter.getCreatedAtTo()));
        }

        return this.findAll(builder, pageable);
    }
}