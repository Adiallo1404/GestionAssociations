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

@Repository
public interface NotificationRepository extends CrudRepository<NotificationEntity, Long>, QuerydslPredicateExecutor<NotificationEntity> {

    List<NotificationEntity> findByDestinataireIdOrderByDateCreationDesc(Long userId);

    List<NotificationEntity> findByDestinataireIdAndStatutOrderByDateCreationDesc(Long userId, NotificationEntity.StatutNotification statut);

    default Page<NotificationEntity> findAllByFilters(Long destinataireId, Long associationId, NotificationEntity.StatutNotification statut, NotificationEntity.TypeNotification typeNotification, @NonNull Pageable pageable) {
        BooleanBuilder builder = new BooleanBuilder();

        if (destinataireId != null) {
            builder.and(QNotificationEntity.notificationEntity.destinataire.id.eq(destinataireId));
        }

        if (associationId != null) {
            builder.and(QNotificationEntity.notificationEntity.association.id.eq(associationId));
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
