package com.mssys.retail.command.messaging;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.mssys.retail.command.application.ports.in.messaging.DomainEventPublisher;
import com.mssys.retail.shared.events.DomainEvent;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

@Component
public class DomainEventPublisherImpl implements DomainEventPublisher {

    private final KafkaTemplate<String, String> kafka;
    private final ObjectMapper om;
    private final String topic;

    DomainEventPublisherImpl(
            KafkaTemplate<String, String> kafka,
            ObjectMapper om,
            @Value("${app.kafka.topics.domain-events:domain-events}") String topic) {
        this.kafka = kafka;
        this.om = om;
        this.topic = topic;
    }

    @Override
    public void publish(DomainEvent event) {
        ObjectNode root = om.valueToTree(event);

        String json = root.toString();

        kafka.send(topic, event.eventId().toString(), json);
    }

    @Override
    public void publishRaw(String topic, String key, String eventType, JsonNode payload) {
        ObjectNode root = om.createObjectNode();
        root.put("eventType", eventType);
        root.put("eventId", UUID.randomUUID().toString());
        root.put("occurredAt", Instant.now().toString());
        root.set("payload", payload);

        kafka.send(topic, key, root.toString());
    }
}
