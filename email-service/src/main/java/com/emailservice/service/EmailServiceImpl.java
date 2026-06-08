package com.emailservice.service;

import com.common.dto.NotificationEvent;
import com.common.enums.NotificationStatus;
import com.emailservice.handler.DeliveryStatusHandler;
import com.emailservice.strategy.EmailSendException;
import com.emailservice.strategy.EmailSenderStrategy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * LLD Pattern: Service Layer orchestrating Strategy + Template Method (Handler)
 *
 * Flow:
 * 1. Delegate send to EmailSenderStrategy (Strategy Pattern)
 * 2. On success → DeliveryStatusHandler.markSent()
 * 3. On failure → DeliveryStatusHandler.markFailed() and re-throw for Kafka retry
 * 4. DLQ events → DeliveryStatusHandler.markDlq() — no re-throw, terminal state
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

    private final EmailSenderStrategy emailSenderStrategy;
    private final DeliveryStatusHandler statusHandler;

    @Override
    public void processEmail(NotificationEvent event) {
        log.info("Processing email | eventId={} | to={} | sender={}",
                event.getEventId(), event.getEmail(), emailSenderStrategy.getSenderName());

        try {
            emailSenderStrategy.send(event);
            statusHandler.markSent(event);
            log.info("Email delivery completed | eventId={}", event.getEventId());

        } catch (EmailSendException e) {
            log.error("Email delivery failed | eventId={} | retry={} | error={}",
                    event.getEventId(), event.getRetryCount(), e.getMessage());
            event.setRetryCount(event.getRetryCount() + 1);
            statusHandler.markFailed(event, e.getMessage());
            // Re-throw so Kafka's DefaultErrorHandler can apply retry + DLQ logic
            throw e;

        } catch (Exception e) {
            log.error("Unexpected error during email processing | eventId={}", event.getEventId(), e);
            statusHandler.markFailed(event, "Unexpected: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }

    @Override
    public void processDlq(NotificationEvent event) {
        log.warn("Event reached DLQ — no further retries | eventId={} | retryCount={}",
                event.getEventId(), event.getRetryCount());
        statusHandler.markDlq(event, "Max retries exceeded — moved to DLQ");
    }
}
