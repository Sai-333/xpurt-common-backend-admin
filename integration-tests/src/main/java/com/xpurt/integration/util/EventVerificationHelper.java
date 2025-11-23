package com.xpurt.integration.util;

import com.xpurt.common.event.DomainEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.serializer.JsonDeserializer;
import org.springframework.stereotype.Component;
import org.testcontainers.containers.KafkaContainer;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.concurrent.TimeUnit;

/**
 * Helper utility for verifying Kafka events in tests.
 */
@Component
public class EventVerificationHelper {

    private final KafkaContainer kafkaContainer;
    private final KafkaTemplate<String, DomainEvent> kafkaTemplate;

    public EventVerificationHelper(KafkaContainer kafkaContainer, KafkaTemplate<String, DomainEvent> kafkaTemplate) {
        this.kafkaContainer = kafkaContainer;
        this.kafkaTemplate = kafkaTemplate;
    }

    /**
     * Consumes events from a topic and returns them.
     * Note: In a real test, you'd use a proper Kafka consumer.
     * This is a simplified version for testing.
     */
    public List<DomainEvent> consumeEvents(String topic, int expectedCount, Duration timeout) {
        // In a real implementation, you'd use KafkaConsumer to read events
        // For now, we'll rely on the event producer being called and verify via DB state
        // This is a placeholder that can be enhanced with actual Kafka consumer logic
        return new ArrayList<>();
    }

    /**
     * Verifies that an event was published by checking if the expected side effects occurred.
     * This is a pragmatic approach when direct event consumption is complex.
     */
    public boolean verifyEventPublished(String eventType, Runnable sideEffectCheck) {
        try {
            sideEffectCheck.run();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Waits for a condition to be true, useful for async event processing.
     */
    public void waitForCondition(Runnable conditionCheck, Duration timeout) throws InterruptedException {
        long startTime = System.currentTimeMillis();
        long timeoutMillis = timeout.toMillis();
        
        while (System.currentTimeMillis() - startTime < timeoutMillis) {
            try {
                conditionCheck.run();
                return;
            } catch (AssertionError e) {
                Thread.sleep(100);
            }
        }
        throw new AssertionError("Condition not met within timeout");
    }
}

