package com.techtorque.notification_service.service;

import com.techtorque.notification_service.dto.NotificationRequest;
import com.techtorque.notification_service.dto.NotificationResponse;
import com.techtorque.notification_service.model.Notification;
import com.techtorque.notification_service.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final EmailService emailService;

    @Transactional
    public NotificationResponse createNotification(NotificationRequest request) {
        log.info("Creating notification for user: {} of type: {}", request.getUserId(), request.getType());

        // Create notification entity
        Notification notification = Notification.builder()
            .userId(request.getUserId())
            .type(request.getType())
            .category(request.getCategory())
            .subject(request.getSubject())
            .message(request.getMessage())
            .recipientEmail(request.getRecipientEmail())
            .recipientPhone(request.getRecipientPhone())
            .status("PENDING")
            .build();

        notification = notificationRepository.save(notification);

        // Send notification asynchronously
        sendNotificationAsync(notification);

        return mapToResponse(notification);
    }

    @Async
    public void sendNotificationAsync(Notification notification) {
        try {
            log.info("Sending notification ID: {} of type: {}", notification.getId(), notification.getType());

            switch (notification.getType()) {
                case "EMAIL":
                    if (emailService.isEmailConfigured()) {
                        emailService.sendEmail(notification);
                        updateNotificationStatus(notification.getId(), "SENT", null);
                    } else {
                        log.warn("Email not configured, marking as SENT without actual sending");
                        updateNotificationStatus(notification.getId(), "SENT", null);
                    }
                    break;

                case "IN_APP":
                    // In-app notifications are already stored in DB, just mark as sent
                    updateNotificationStatus(notification.getId(), "SENT", null);
                    log.info("In-app notification sent: {}", notification.getId());
                    break;

                case "SMS":
                    // SMS integration would go here
                    log.warn("SMS notifications not yet implemented");
                    updateNotificationStatus(notification.getId(), "SENT", "SMS not implemented");
                    break;

                default:
                    throw new IllegalArgumentException("Unknown notification type: " + notification.getType());
            }

        } catch (Exception e) {
            log.error("Failed to send notification ID: {}. Error: {}", notification.getId(), e.getMessage());
            updateNotificationStatus(notification.getId(), "FAILED", e.getMessage());
        }
    }

    @Transactional
    public void updateNotificationStatus(Long notificationId, String status, String errorMessage) {
        notificationRepository.findById(notificationId).ifPresent(notification -> {
            notification.setStatus(status);
            if ("SENT".equals(status)) {
                notification.setSentAt(LocalDateTime.now());
            }
            if (errorMessage != null) {
                notification.setErrorMessage(errorMessage);
            }
            notificationRepository.save(notification);
        });
    }

    public List<NotificationResponse> getUserNotifications(String userId) {
        log.info("Fetching notifications for user: {}", userId);
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId)
            .stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }

    public List<NotificationResponse> getUnreadNotifications(String userId) {
        log.info("Fetching unread notifications for user: {}", userId);
        return notificationRepository.findUnreadNotifications(userId)
            .stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }

    public long getUnreadCount(String userId) {
        return notificationRepository.countByUserIdAndReadAtIsNull(userId);
    }

    @Transactional
    public void markAsRead(Long notificationId) {
        notificationRepository.findById(notificationId).ifPresent(notification -> {
            notification.setReadAt(LocalDateTime.now());
            notification.setStatus("READ");
            notificationRepository.save(notification);
            log.info("Notification {} marked as read", notificationId);
        });
    }

    @Transactional
    public void markAllAsRead(String userId) {
        List<Notification> unreadNotifications = notificationRepository.findUnreadNotifications(userId);
        unreadNotifications.forEach(notification -> {
            notification.setReadAt(LocalDateTime.now());
            notification.setStatus("READ");
        });
        notificationRepository.saveAll(unreadNotifications);
        log.info("Marked {} notifications as read for user {}", unreadNotifications.size(), userId);
    }

    @Transactional
    public void deleteNotification(Long notificationId) {
        notificationRepository.deleteById(notificationId);
        log.info("Notification {} deleted", notificationId);
    }

    // Cleanup old notifications - runs daily at midnight
    @Scheduled(cron = "0 0 0 * * *")
    @Transactional
    public void cleanupOldNotifications() {
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(30);
        List<Notification> oldNotifications = notificationRepository.findOldNotifications(cutoffDate);

        if (!oldNotifications.isEmpty()) {
            notificationRepository.deleteAll(oldNotifications);
            log.info("Cleaned up {} old notifications", oldNotifications.size());
        }
    }

    // Retry failed notifications - runs every hour
    @Scheduled(fixedRate = 3600000) // 1 hour
    public void retryFailedNotifications() {
        List<Notification> failedNotifications = notificationRepository.findByStatus("FAILED");

        for (Notification notification : failedNotifications) {
            log.info("Retrying failed notification ID: {}", notification.getId());
            notification.setStatus("PENDING");
            notificationRepository.save(notification);
            sendNotificationAsync(notification);
        }
    }

    private NotificationResponse mapToResponse(Notification notification) {
        return NotificationResponse.builder()
            .id(notification.getId())
            .userId(notification.getUserId())
            .type(notification.getType())
            .category(notification.getCategory())
            .subject(notification.getSubject())
            .message(notification.getMessage())
            .status(notification.getStatus())
            .sentAt(notification.getSentAt())
            .readAt(notification.getReadAt())
            .createdAt(notification.getCreatedAt())
            .build();
    }
}
