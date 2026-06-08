package com.notificationservice.observer;

import com.common.dto.NotificationEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * LLD Pattern: Observer Pattern (Concrete Observer)
 * Tracks per-type notification counts in memory (extendable to Prometheus/Micrometer).
 */
@Slf4j
@Component
public class MetricsObserver implements NotificationObserver {

    // Thread-safe counter per notification type
    private final ConcurrentHashMap<String, AtomicLong> counters = new ConcurrentHashMap<>();

    @Override
    public void onNotificationPublished(NotificationEvent event) {
        String key = "notification.published." + event.getType().name().toLowerCase();
        counters.computeIfAbsent(key, k -> new AtomicLong(0)).incrementAndGet();

        log.debug("[METRICS] Counter incremented: {} = {}",
                key, counters.get(key).get());
    }

    /** Expose counters for health/monitoring endpoints. */
    public ConcurrentHashMap<String, AtomicLong> getCounters() {
        return counters;
    }
}
