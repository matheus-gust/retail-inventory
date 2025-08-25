package com.mssys.retail.query.infra.messaging;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mssys.retail.query.infra.projector.InventoryProjector;
import com.mssys.retail.query.infra.projector.ProductProjector;
import com.mssys.retail.query.infra.projector.WarehouseProjector;
import com.mssys.retail.shared.events.DomainEventType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import static com.mssys.retail.query.infra.messaging.MessageHeadersUtil.HDR_EVENT_TYPE;

@Slf4j
@Component
@RequiredArgsConstructor
public class DomainEventConsumer {

    private final ObjectMapper om;
    private final ProductProjector productProjector;
    private final WarehouseProjector warehouseProjector;
    private final InventoryProjector inventoryProjector;
    private final IdempotentEventService idempotent;

    @KafkaListener(
            topics = "${app.kafka.topics.domain-events:domain-events}",
            groupId = "${spring.application.name:retail-query}"
    )
    public void onEvent(
            ConsumerRecord<String, Object> rec,
            @Header(name = KafkaHeaders.RECEIVED_TOPIC, required = false) String topic,
            @Header(name = KafkaHeaders.RECEIVED_PARTITION, required = false) Integer partition,
            @Header(name = KafkaHeaders.OFFSET, required = false) Long offset
    ) throws Exception {

        if (topic != null && partition != null && offset != null) {
            if (idempotent.alreadyProcessed(topic, partition, offset)) {
                log.debug("Skip already processed event {}-{}@{}", topic, partition, offset);
                return;
            }
        }

        JsonNode root = toJsonNode(rec.value());

        String eventType = MessageHeadersUtil.getHeaderAsString(rec.headers(), HDR_EVENT_TYPE);
        if (eventType == null || eventType.isBlank()) {
            eventType = root.path("eventType").asText(null);
        }
        if (eventType == null) {
            log.warn("Ignoring message without eventType. key={}, topic={}", rec.key(), topic);
            return;
        }

        final DomainEventType typeEnum;
        try {
            typeEnum = DomainEventType.fromValue(eventType);
        } catch (IllegalArgumentException e) {
            log.warn("Unrecognized eventType='{}' - ignoring.", eventType);
            return;
        }

        JsonNode payload = root.hasNonNull("payload") ? root.get("payload") : root;

        switch (typeEnum) {
            case PRODUCT_CREATED -> productProjector.onProductCreated(payload);
            case PRODUCT_UPDATED -> productProjector.onProductUpdated(payload);
            case PRODUCT_REMOVED -> productProjector.onProductDeleted(payload);


            case WAREHOUSE_CREATED -> warehouseProjector.onWarehouseCreated(payload);
            case WAREHOUSE_UPDATED -> warehouseProjector.onWarehouseUpdated(payload);
            case WAREHOUSE_REMOVED -> warehouseProjector.onWarehouseDeleted(payload);

            case INVENTORY_ADJUSTED -> inventoryProjector.onInventoryAdjusted(payload);
            case STOCK_RESERVED     -> inventoryProjector.onStockReserved(payload);
            case STOCK_RELEASED     -> inventoryProjector.onStockReleased(payload);
            case STOCK_REPLENISHED  -> inventoryProjector.onStockReplenished(payload);
            case INVENTORY_SALE_REGISTERED -> inventoryProjector.onInventorySaleRegistered(payload);
            case INVENTORY_THRESHOLDS_SET  -> inventoryProjector.onInventoryThresholdsSet(payload);
            case INVENTORY_MOVED           -> inventoryProjector.onInventoryMoved(payload);

            default -> log.debug("Event {} ignored (no projector).", typeEnum);
        }

        if (topic != null && partition != null && offset != null) {
            idempotent.markProcessed(topic, partition, offset);
        }
    }

    private JsonNode toJsonNode(Object value) throws Exception {
        if (value instanceof JsonNode jn) return jn;
        if (value instanceof String s)    return om.readTree(s);
        if (value instanceof byte[] b)    return om.readTree(b);
        return om.valueToTree(value);
    }
}
