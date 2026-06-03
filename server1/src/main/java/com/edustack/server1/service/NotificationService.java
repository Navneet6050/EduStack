package com.edustack.server1.service;

import com.edustack.server1.config.AppProperties;
import com.edustack.server1.model.EducatorRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {
    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    private final AppProperties properties;
    private final JavaMailSender mailSender;
    private final String mailUsername;
    private final String mailPassword;

    public NotificationService(AppProperties properties, JavaMailSender mailSender,
                               @Value("${spring.mail.username:}") String mailUsername,
                               @Value("${spring.mail.password:}") String mailPassword) {
        this.properties = properties;
        this.mailSender = mailSender;
        this.mailUsername = mailUsername == null ? "" : mailUsername.trim();
        this.mailPassword = mailPassword == null ? "" : mailPassword.trim();
    }

    public String notifyAdminOfEducatorRequest(EducatorRequest request) {
        String adminEmail = properties.getAdminEmail() == null ? "" : properties.getAdminEmail().trim();
        if (adminEmail.isBlank()) {
            log.warn("Educator request {} was saved, but ADMIN_EMAIL is not configured.", request.getId());
            return "Request saved, but admin email is not configured.";
        }
        if (mailUsername.isBlank() || mailPassword.isBlank()) {
            log.warn("Educator request {} was saved, but mail credentials are not configured.", request.getId());
            return "Request saved, but mail credentials are missing. Set ADMIN_PASS or MAIL_PASSWORD.";
        }

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(mailUsername);
        message.setTo(adminEmail);
        message.setSubject("New educator approval request");
        message.setText("""
                A new educator has requested access on EduStack.

                Name: %s
                Email: %s
                Request ID: %s

                Review it here:
                %s/admin/dashboard
                """.formatted(
                blankToFallback(request.getUserName(), "Name not provided"),
                blankToFallback(request.getUserEmail(), "Email not provided"),
                request.getId(),
                properties.getFrontendUrl()
        ));

        try {
            mailSender.send(message);
            return "Request sent to admin for approval.";
        } catch (MailException error) {
            log.warn("Educator request {} was saved, but admin notification email failed.", request.getId(), error);
            return "Request saved, but admin email could not be sent: " + error.getMostSpecificCause().getMessage();
        }
    }

    private String blankToFallback(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
    }
}
