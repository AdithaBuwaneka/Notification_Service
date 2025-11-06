package com.techtorque.notification_service.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "notifications")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String userId;

    @Column(nullable = false)
    private String type; // EMAIL, IN_APP, SMS

    @Column(nullable = false)
    private String category; // APPOINTMENT, SERVICE, PAYMENT, PROJECT

    @Column(nullable = false)
    private String subject;

    @Column(columnDefinition = "TEXT")
    private String message;

    private String recipientEmail;
    private String recipientPhone;

    @Column(nullable = false)
    private String status; // PENDING, SENT, FAILED, READ

    private LocalDateTime sentAt;
    private LocalDateTime readAt;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    private String errorMessage;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (status == null) {
            status = "PENDING";
        }
    }
}
