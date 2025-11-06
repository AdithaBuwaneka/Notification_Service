package com.techtorque.notification_service.service;

import com.techtorque.notification_service.model.Notification;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;
    private final SpringTemplateEngine templateEngine;

    @Value("${notification.email.from}")
    private String fromEmail;

    @Value("${notification.email.from-name}")
    private String fromName;

    @Async
    public void sendEmail(Notification notification) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail, fromName);
            helper.setTo(notification.getRecipientEmail());
            helper.setSubject(notification.getSubject());

            // Build email content based on category
            String htmlContent = buildEmailContent(notification);
            helper.setText(htmlContent, true);

            mailSender.send(message);
            log.info("Email sent successfully to: {}", notification.getRecipientEmail());

        } catch (Exception e) {
            log.error("Failed to send email to: {}. Error: {}",
                notification.getRecipientEmail(), e.getMessage());
            throw new RuntimeException("Failed to send email: " + e.getMessage());
        }
    }

    private String buildEmailContent(Notification notification) {
        Context context = new Context();
        context.setVariable("subject", notification.getSubject());
        context.setVariable("message", notification.getMessage());
        context.setVariable("category", notification.getCategory());

        // Use template based on category if available, otherwise use generic
        String template = "email-" + notification.getCategory().toLowerCase();

        try {
            return templateEngine.process(template, context);
        } catch (Exception e) {
            log.warn("Template {} not found, using generic template", template);
            return templateEngine.process("email-generic", context);
        }
    }

    public boolean isEmailConfigured() {
        try {
            return mailSender != null && fromEmail != null && !fromEmail.contains("your-email");
        } catch (Exception e) {
            return false;
        }
    }
}
