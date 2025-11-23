package com.xpurt.common.infra.messaging;

import com.xpurt.common.event.DomainEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class KafkaEventProducer implements EventProducer {
    private final KafkaTemplate<String, DomainEvent> kafkaTemplate;

    @Override
    public void publish(String topic, DomainEvent event) {
        try {
            kafkaTemplate.send(topic, event.getEventId().toString(), event);
            log.info("Published event {} to topic {}", event.getEventType(), topic);
        } catch (Exception e) {
            log.error("Failed to publish event {} to topic {}", event.getEventType(), topic, e);
            throw new RuntimeException("Failed to publish event", e);
        }
    }
}

