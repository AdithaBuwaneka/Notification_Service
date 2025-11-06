package com.techtorque.notification_service.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationRequest {

    @NotBlank(message = "User ID is required")
    private String userId;

    @NotBlank(message = "Type is required")
    private String type; // EMAIL, IN_APP, SMS

    @NotBlank(message = "Category is required")
    private String category; // APPOINTMENT, SERVICE, PAYMENT, PROJECT

    @NotBlank(message = "Subject is required")
    private String subject;

    @NotBlank(message = "Message is required")
    private String message;

    @Email(message = "Invalid email format")
    private String recipientEmail;

    private String recipientPhone;

    // Template data for email templates
    private Object templateData;
}
