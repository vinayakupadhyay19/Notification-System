package com.notificationservice.factory;

import com.common.enums.NotificationType;
import com.notificationservice.strategy.NotificationChannelStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * LLD Pattern: Factory Pattern (with Strategy auto-registration)
 * Resolves the correct NotificationChannelStrategy at runtime based on NotificationType.
 *
 * How it works:
 * - Spring injects all beans implementing NotificationChannelStrategy
 * - Factory builds a Map<NotificationType, Strategy> from them
 * - lookup() returns the correct strategy — no if/else chains
 *
 * Benefits:
 * - Open/Closed: adding a new channel = add a new Strategy bean, factory auto-discovers it
 * - Removes conditional branching from business logic
 */
@Slf4j
@Component
public class NotificationChannelFactory {

    private final Map<NotificationType, NotificationChannelStrategy> strategyMap;

    public NotificationChannelFactory(List<NotificationChannelStrategy> strategies) {
        this.strategyMap = strategies.stream()
                .collect(Collectors.toMap(
                        NotificationChannelStrategy::getSupportedType,
                        Function.identity()
                ));
        log.info("NotificationChannelFactory registered strategies: {}", strategyMap.keySet());
    }

    /**
     * Returns the strategy for the given notification type.
     * Throws if no strategy is registered for the type.
     */
    public NotificationChannelStrategy getStrategy(NotificationType type) {
        NotificationChannelStrategy strategy = strategyMap.get(type);
        if (strategy == null) {
            throw new UnsupportedOperationException(
                    "No notification strategy registered for type: " + type
            );
        }
        return strategy;
    }

    public boolean isSupported(NotificationType type) {
        return strategyMap.containsKey(type);
    }
}
