package com.techtorque.notification_service.repository;

import com.techtorque.notification_service.model.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findByUserId(String userId);

    List<Notification> findByUserIdOrderByCreatedAtDesc(String userId);

    List<Notification> findByUserIdAndStatus(String userId, String status);

    List<Notification> findByStatus(String status);

    List<Notification> findByTypeAndStatus(String type, String status);

    @Query("SELECT n FROM Notification n WHERE n.userId = :userId AND n.status = 'SENT' AND n.readAt IS NULL ORDER BY n.createdAt DESC")
    List<Notification> findUnreadNotifications(String userId);

    @Query("SELECT n FROM Notification n WHERE n.createdAt < :cutoffDate")
    List<Notification> findOldNotifications(LocalDateTime cutoffDate);

    long countByUserIdAndReadAtIsNull(String userId);
}
