package com.mssys.retail.command.messaging;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.mssys.retail.command.application.ports.in.messaging.DomainEventPublisher;
import com.mssys.retail.shared.events.DomainEvent;
import com.mssys.retail.shared.events.DomainEventType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DomainEventPublisherImplTest {

    @Mock
    KafkaTemplate<String, String> kafka;

    @Test
    void publish_shouldSerializeEventAndSendToConfiguredTopic() {
        String topic = "domain-events-test";
        ObjectMapper om = mock(ObjectMapper.class);

        DomainEventPublisher publisher = new DomainEventPublisherImpl(kafka, om, topic);

        UUID eventId = UUID.randomUUID();
        @SuppressWarnings("unchecked")
        DomainEvent<Object> event = mock(DomainEvent.class);
        when(event.eventId()).thenReturn(eventId);

        ObjectNode tree = new ObjectMapper().createObjectNode()
                .put("eventType", DomainEventType.PRODUCT_CREATED.name())
                .put("eventId", eventId.toString())
                .put("occurredAt", Instant.now().toString());
        when(om.valueToTree(event)).thenReturn(tree);

        publisher.publish(event);

        verify(kafka).send(eq(topic), eq(eventId.toString()), eq(tree.toString()));
        verifyNoMoreInteractions(kafka);
    }

    @Test
    void publishRaw_shouldBuildEnvelopeAndSend_withTopicAndKey() throws Exception {
        ObjectMapper om = new ObjectMapper();
        String defaultTopicIgnoredHere = "ignored-default";
        DomainEventPublisher publisher = new DomainEventPublisherImpl(kafka, om, defaultTopicIgnoredHere);

        String customTopic = "custom-topic";
        String key = "order-123";
        String eventType = "STOCK_RELEASED";

        ObjectNode payload = om.createObjectNode()
                .put("inventoryId", UUID.randomUUID().toString())
                .put("quantity", 5);

        ArgumentCaptor<String> topicCap = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> keyCap = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> valueCap = ArgumentCaptor.forClass(String.class);

        publisher.publishRaw(customTopic, key, eventType, payload);

        verify(kafka).send(topicCap.capture(), keyCap.capture(), valueCap.capture());
        verifyNoMoreInteractions(kafka);

        assertEquals(customTopic, topicCap.getValue(), "topic deve ser o informado em publishRaw");
        assertEquals(key, keyCap.getValue(), "key deve ser a informada em publishRaw");

        String json = valueCap.getValue();
        JsonNode root = om.readTree(json);

        assertEquals(eventType, root.get("eventType").asText(), "eventType deve estar no envelope");
        assertTrue(root.hasNonNull("eventId"), "eventId deve existir");
        assertDoesNotThrow(() -> UUID.fromString(root.get("eventId").asText()));

        assertTrue(root.hasNonNull("occurredAt"), "occurredAt deve existir");
        assertDoesNotThrow(() -> Instant.parse(root.get("occurredAt").asText()));

        assertTrue(root.hasNonNull("payload"), "payload deve existir");
        assertEquals(payload.get("inventoryId").asText(), root.get("payload").get("inventoryId").asText());
        assertEquals(payload.get("quantity").asInt(), root.get("payload").get("quantity").asInt());
    }
}
