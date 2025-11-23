package com.xpurt.common.infra.messaging;

import com.xpurt.common.event.DomainEvent;

public interface EventProducer {
    void publish(String topic, DomainEvent event);
}

