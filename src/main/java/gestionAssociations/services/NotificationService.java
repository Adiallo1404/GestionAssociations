package gestionAssociations.services;

import gestionAssociations.dto.NotificationDto;
import gestionAssociations.enums.StatutNotification;
import gestionAssociations.enums.TypeNotification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

public interface NotificationService {

    /**
     * Creates a new notification for a recipient.
     * The status defaults to NON_LUE and the creation date is set automatically.
     *
     * @param dto the notification data to create
     * @return the created notification
     */
    NotificationDto createNotification(NotificationDto dto);

    /**
     * Retrieves a notification by its ID.
     * Access is restricted to the recipient and super admins.
     *
     * @param id the ID of the notification
     * @return the notification found
     */
    NotificationDto getNotificationById(Long id);

    /**
     * Marks a notification as read and sets its read date.
     * Access is restricted to the recipient.
     *
     * @param id the ID of the notification to mark as read
     * @return the updated notification
     */
    NotificationDto markAsRead(Long id);

    /**
     * Deletes a notification by its ID.
     * Access is restricted to the recipient and super admins.
     *
     * @param id the ID of the notification to delete
     */
    void deleteNotification(Long id);

    /**
     * Returns the latest unread, non-expired notifications for the current user,
     * limited to 10 results. Used for incremental polling.
     *
     * @param lastDate only return notifications created after this date, or null to return the latest 10 regardless of date
     * @return a list of unread notifications, most recent first
     */
    List<NotificationDto> getLatestUnreadNotifications(LocalDateTime lastDate);

    /**
     * Returns a paginated list of notifications matching the given filter criteria.
     * Results are automatically scoped to the caller's associations based on their role.
     *
     * @param destinataireId   filter by recipient user ID (optional)
     * @param associationId    filter by association ID (optional)
     * @param statut           filter by notification status (optional)
     * @param typeNotification filter by notification type (optional)
     * @param pageable         pagination and sorting information
     * @return a page of matching notifications
     */
    Page<NotificationDto> getNotificationsByFilters(Long destinataireId, Long associationId,
                                                    StatutNotification statut, TypeNotification typeNotification,
                                                    Pageable pageable);
}