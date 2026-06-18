package gestionAssociations.repository;

import com.querydsl.core.BooleanBuilder;
import gestionAssociations.entity.NotificationEntity;
import gestionAssociations.entity.QNotificationEntity;
import gestionAssociations.enums.StatutNotification;
import gestionAssociations.enums.TypeNotification;
import lombok.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Repository
public interface NotificationRepository extends JpaRepository<NotificationEntity, Long>, QuerydslPredicateExecutor<NotificationEntity> {

    List<NotificationEntity> findByDestinataireIdOrderByDateCreationDesc(Long userId);

    List<NotificationEntity> findTop10ByDestinataireIdAndStatutOrderByDateCreationDesc(
            Long destinataireId,
            StatutNotification statut
    );

    List<NotificationEntity> findByDestinataireIdAndStatutAndDateCreationAfterOrderByDateCreationDesc(
            Long destinataireId,
            StatutNotification statut,
            LocalDateTime dateCreation
    );

    // Returns the 10 most recent unread, non-expired notifications for a user,
    // optionally limited to those created after lastDate (used for incremental polling)
    default List<NotificationEntity> findLatestUnreadWithFilters(Long userId, LocalDateTime lastDate) {

        QNotificationEntity q = QNotificationEntity.notificationEntity;

        BooleanBuilder builder = new BooleanBuilder();
        builder.and(q.destinataire.id.eq(userId));
        builder.and(q.statut.eq(StatutNotification.NON_LUE));

        if (lastDate != null) {
            builder.and(q.dateCreation.after(lastDate));
        }

        // Exclude expired notifications
        builder.and(q.dateExpiration.isNull().or(q.dateExpiration.after(LocalDateTime.now())));

        Pageable top10 = PageRequest.of(0, 10, Sort.by("dateCreation").descending());
        return this.findAll(builder, top10).getContent();
    }

    default Page<NotificationEntity> findAllByFilters(
            Long destinataireId,
            Long associationId,
            Set<Long> associationIds,
            StatutNotification statut,
            TypeNotification typeNotification,
            @NonNull Pageable pageable
    ) {
        QNotificationEntity q = QNotificationEntity.notificationEntity;
        BooleanBuilder builder = new BooleanBuilder();

        if (destinataireId != null)
            builder.and(q.destinataire.id.eq(destinataireId));

        // Single association filter takes precedence over the set-based filter
        if (associationId != null)
            builder.and(q.association.id.eq(associationId));
        else if (associationIds != null && !associationIds.isEmpty())
            builder.and(q.association.id.in(associationIds));

        if (statut != null)
            builder.and(q.statut.eq(statut));

        if (typeNotification != null)
            builder.and(q.typeNotification.eq(typeNotification));

        return this.findAll(builder, pageable);
    }
}