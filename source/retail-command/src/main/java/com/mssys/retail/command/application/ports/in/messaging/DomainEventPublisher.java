package com.mssys.retail.command.application.ports.in.messaging;

import com.fasterxml.jackson.databind.JsonNode;
import com.mssys.retail.shared.events.DomainEvent;

public interface DomainEventPublisher {
    void publish(DomainEvent event);
    void publishRaw(String topic, String key, String eventType, JsonNode payload);
}
