package com.emailservice.strategy;

/**
 * LLD Pattern: Custom Exception (Domain Exception)
 * Wraps email-sending failures with meaningful context.
 * Extends RuntimeException so it propagates without forced try-catch.
 */
public class EmailSendException extends RuntimeException {

    private final String eventId;

    public EmailSendException(String eventId, String message, Throwable cause) {
        super(message, cause);
        this.eventId = eventId;
    }

    public EmailSendException(String eventId, String message) {
        super(message);
        this.eventId = eventId;
    }

    public String getEventId() {
        return eventId;
    }
}
