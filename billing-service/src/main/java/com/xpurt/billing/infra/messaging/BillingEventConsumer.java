package com.xpurt.billing.infra.messaging;

import com.xpurt.common.event.DomainEvent;
import com.xpurt.common.event.SubscriptionCreatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class BillingEventConsumer {
    // TODO: Inject invoice generation service

    @KafkaListener(topics = "subscription-created", groupId = "billing-service")
    public void handleSubscriptionCreated(DomainEvent event) {
        if (event instanceof SubscriptionCreatedEvent subEvent) {
            log.info("Received SubscriptionCreatedEvent for subscription {}", subEvent.getSubscriptionId());
            // TODO: Generate invoice for subscription
        }
    }
}

