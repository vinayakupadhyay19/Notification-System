package com.common.enums;

/**
 * LLD Pattern: Enum-based State Machine
 * Models the lifecycle states of a notification.
 * PENDING -> SENT
 *          -> FAILED -> DLQ
 */
public enum NotificationStatus {
    PENDING,
    SENT,
    FAILED,
    DLQ  // Dead Letter Queue — unrecoverable failure
}
