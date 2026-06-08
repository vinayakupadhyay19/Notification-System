package com.emailservice.strategy;

import com.common.dto.NotificationEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

/**
 * LLD Pattern: Strategy Pattern (Concrete) + Dependency Inversion
 * Uses Spring's JavaMailSender abstraction — not raw javax.mail API.
 * Swap SMTP provider by changing application.properties only.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SmtpEmailSenderStrategy implements EmailSenderStrategy {

    private final JavaMailSender mailSender;

    @Override
    public void send(NotificationEvent event) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(event.getEmail());
            message.setSubject(event.getSubject() != null ? event.getSubject() : "Notification");
            message.setText(event.getMessage());

            mailSender.send(message);
            log.info("Email sent successfully | eventId={} | to={}", event.getEventId(), event.getEmail());

        } catch (Exception e) {
            log.error("SMTP send failed | eventId={} | to={} | error={}",
                    event.getEventId(), event.getEmail(), e.getMessage());
            throw new EmailSendException(event.getEventId(), "SMTP send failed: " + e.getMessage(), e);
        }
    }

    @Override
    public String getSenderName() {
        return "SMTP-Sender";
    }
}
