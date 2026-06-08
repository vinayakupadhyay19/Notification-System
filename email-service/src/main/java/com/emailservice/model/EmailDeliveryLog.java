package com.emailservice.model;

import com.common.enums.NotificationStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * LLD Pattern: Entity (Domain Model)
 * Persists email delivery attempts including failures and DLQ events.
 */
@Entity
@Table(name = "email_delivery_log")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmailDeliveryLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String eventId;

    @Column(nullable = false)
    private Long userId;

    @Column
    private String recipientEmail;

    @Column(columnDefinition = "TEXT")
    private String subject;

    @Column(columnDefinition = "TEXT")
    private String message;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NotificationStatus status;

    @Column
    private String errorMessage;

    @Column
    private int retryCount;

    @Column(nullable = false)
    private LocalDateTime processedAt;

    @PrePersist
    protected void onPersist() {
        this.processedAt = LocalDateTime.now();
    }
}
