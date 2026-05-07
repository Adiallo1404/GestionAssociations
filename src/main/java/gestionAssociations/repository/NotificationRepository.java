package gestionAssociations.repository;

import com.querydsl.core.BooleanBuilder;
import gestionAssociations.entity.NotificationEntity;
import gestionAssociations.entity.QNotificationEntity;
import org.springframework.data.domain.Page;
import lombok.NonNull;
import org.springframework.data.domain.Pageable;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Repository
public interface NotificationRepository extends CrudRepository<NotificationEntity, Long>, QuerydslPredicateExecutor<NotificationEntity> {

    List<NotificationEntity> findByDestinataireIdOrderByDateCreationDesc(Long userId);

    List<NotificationEntity> findTop10ByDestinataireIdAndStatutOrderByDateCreationDesc(
            Long destinataireId,
            NotificationEntity.StatutNotification statut
    );

    List<NotificationEntity> findByDestinataireIdAndStatutAndDateCreationAfterOrderByDateCreationDesc(
            Long destinataireId,
            NotificationEntity.StatutNotification statut,
            LocalDateTime dateCreation
    );



    default List<NotificationEntity> findLatestUnreadWithFilters(
            Long userId,
            LocalDateTime lastDate
    ) {

        QNotificationEntity q = QNotificationEntity.notificationEntity;

        BooleanBuilder builder = new BooleanBuilder();

        // 👤 user
        builder.and(q.destinataire.id.eq(userId));

        // 🔴 uniquement NON_LUE
        builder.and(q.statut.eq(NotificationEntity.StatutNotification.NON_LUE));

        // ⏱️ polling incremental
        if (lastDate != null) {
            builder.and(q.dateCreation.after(lastDate));
        }

        // ⛔ exclusion notifications expirées
        builder.and(
                q.dateExpiration.isNull()
                        .or(q.dateExpiration.after(LocalDateTime.now()))
        );

        Iterable<NotificationEntity> result = this.findAll(builder);

        return ((List<NotificationEntity>) result)
                .stream()
                .sorted((a, b) -> b.getDateCreation().compareTo(a.getDateCreation()))
                .limit(10)
                .toList();
    }


    default Page<NotificationEntity> findAllByFilters(
            Long destinataireId,
            Long associationId,
            NotificationEntity.StatutNotification statut,
            NotificationEntity.TypeNotification typeNotification,
            @NonNull Pageable pageable
    ) {
        return findAllByFilters(
                destinataireId,
                associationId,
                null,
                statut,
                typeNotification,
                pageable
        );
    }

    default Page<NotificationEntity> findAllByFilters(
            Long destinataireId,
            Long associationId,
            Set<Long> associationIds,
            NotificationEntity.StatutNotification statut,
            NotificationEntity.TypeNotification typeNotification,
            @NonNull Pageable pageable
    ) {

        BooleanBuilder builder = new BooleanBuilder();

        if (destinataireId != null) {
            builder.and(QNotificationEntity.notificationEntity.destinataire.id.eq(destinataireId));
        }

        if (associationId != null) {
            builder.and(QNotificationEntity.notificationEntity.association.id.eq(associationId));
        }

        if (associationIds != null && !associationIds.isEmpty()) {
            builder.and(QNotificationEntity.notificationEntity.association.id.in(associationIds));
        }

        if (statut != null) {
            builder.and(QNotificationEntity.notificationEntity.statut.eq(statut));
        }

        if (typeNotification != null) {
            builder.and(QNotificationEntity.notificationEntity.typeNotification.eq(typeNotification));
        }

        return this.findAll(builder, pageable);
    }
}