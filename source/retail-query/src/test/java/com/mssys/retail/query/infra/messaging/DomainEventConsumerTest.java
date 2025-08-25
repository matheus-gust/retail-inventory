package com.mssys.retail.query.infra.messaging;

import com.mssys.retail.query.infra.projector.InventoryProjector;
import com.mssys.retail.query.infra.projector.ProductProjector;
import com.mssys.retail.query.infra.projector.WarehouseProjector;
import com.mssys.retail.shared.events.DomainEventType;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.nio.charset.StandardCharsets;

import static com.mssys.retail.query.infra.messaging.MessageHeadersUtil.HDR_EVENT_TYPE;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DomainEventConsumerTest {

    @Mock ProductProjector productProjector;
    @Mock WarehouseProjector warehouseProjector;
    @Mock InventoryProjector inventoryProjector;
    @Mock IdempotentEventService idempotent;

    DomainEventConsumer consumer;

    @BeforeEach
    void setUp() {
        consumer = new DomainEventConsumer(new com.fasterxml.jackson.databind.ObjectMapper(),
                productProjector, warehouseProjector, inventoryProjector, idempotent);
    }

    /** Helper: cria um ConsumerRecord e, se eventType != null, adiciona header HDR_EVENT_TYPE. */
    private ConsumerRecord<String, Object> recordWithHeader(String topic, int partition, long offset,
                                                            String eventType, String json) {
        ConsumerRecord<String, Object> rec = new ConsumerRecord<>(topic, partition, offset, "key", json);
        if (eventType != null) {
            rec.headers().add(HDR_EVENT_TYPE, eventType.getBytes(StandardCharsets.UTF_8));
        }
        return rec;
    }

    @Test
    void deveRoteiarPorHeader_eventType_ProductCreated_eMarcarProcessado() throws Exception {
        String topic = "domain-events";
        int partition = 0;
        long offset = 10L;

        String eventType = DomainEventType.PRODUCT_CREATED.value();
        String json = "{\"payload\":{\"productId\":\"11111111-1111-1111-1111-111111111111\",\"sku\":\"ABC\"}}";

        ConsumerRecord<String, Object> rec = recordWithHeader(topic, partition, offset, eventType, json);

        when(idempotent.alreadyProcessed(topic, partition, offset)).thenReturn(false);

        consumer.onEvent(rec, topic, partition, offset);

        verify(productProjector, times(1)).onProductCreated(any());
        verify(idempotent).markProcessed(topic, partition, offset);
    }

    @Test
    void deveIgnorarQuandoJaProcessado() throws Exception {
        ConsumerRecord<String, Object> rec = recordWithHeader(
                "domain-events", 1, 20L,
                DomainEventType.WAREHOUSE_UPDATED.value(),
                "{\"payload\":{\"warehouseId\":\"11111111-1111-1111-1111-111111111111\",\"name\":\"N\"}}"
        );

        when(idempotent.alreadyProcessed("domain-events", 1, 20L)).thenReturn(true);

        consumer.onEvent(rec, "domain-events", 1, 20L);

        verifyNoInteractions(productProjector, warehouseProjector, inventoryProjector);
        verify(idempotent, never()).markProcessed(any(), any(), any());
    }

    @Test
    void deveUsarCampoEventTypeNoCorpoQuandoHeaderAusente() throws Exception {
        // sem header; usa root.eventType e root.payload
        String et = DomainEventType.WAREHOUSE_CREATED.value();
        String json = "{\"eventType\":\"" + et + "\",\"payload\":{\"warehouseId\":\"11111111-1111-1111-1111-111111111111\",\"name\":\"X\"}}";
        ConsumerRecord<String, Object> rec = new ConsumerRecord<>("domain-events", 0, 0L, "key", json);

        when(idempotent.alreadyProcessed("domain-events", 0, 0L)).thenReturn(false);

        consumer.onEvent(rec, "domain-events", 0, 0L);

        verify(warehouseProjector).onWarehouseCreated(any());
        verify(idempotent).markProcessed("domain-events", 0, 0L);
    }

    @Test
    void deveIgnorarEventTypeDesconhecido() throws Exception {
        ConsumerRecord<String, Object> rec = recordWithHeader(
                "domain-events", 0, 1L,
                "NOT_A_REAL_TYPE",
                "{\"payload\":{\"foo\":\"bar\"}}"
        );

        when(idempotent.alreadyProcessed("domain-events", 0, 1L)).thenReturn(false);

        consumer.onEvent(rec, "domain-events", 0, 1L);

        verifyNoInteractions(productProjector, warehouseProjector, inventoryProjector);
        verify(idempotent, never()).markProcessed(any(), any(), any());
    }

    @Test
    void inventoryAdjusted_deveChamarProjectorComJsonDiretoSemPayloadWrapper() throws Exception {
        String et = DomainEventType.INVENTORY_ADJUSTED.value();
        String json = "{\"sku\":\"ABC\",\"warehouseId\":\"11111111-1111-1111-1111-111111111111\",\"quantityDamaged\":2}";
        ConsumerRecord<String, Object> rec = recordWithHeader("domain-events", 2, 33L, et, json);

        when(idempotent.alreadyProcessed("domain-events", 2, 33L)).thenReturn(false);

        consumer.onEvent(rec, "domain-events", 2, 33L);

        verify(inventoryProjector).onInventoryAdjusted(any());
        verify(idempotent).markProcessed("domain-events", 2, 33L);
    }

    @Test
    void aceitaValueComoByteArray() throws Exception {
        String et = DomainEventType.STOCK_RESERVED.value();
        String body = "{\"eventType\":\"" + et + "\",\"payload\":{\"sku\":\"S\",\"warehouseId\":\"11111111-1111-1111-1111-111111111111\",\"quantity\":1}}";
        byte[] jsonBytes = body.getBytes(StandardCharsets.UTF_8);

        // value como byte[] e sem header -> consumer usará eventType do body
        ConsumerRecord<String, Object> rec = new ConsumerRecord<>("domain-events", 0, 5L, "key", jsonBytes);

        when(idempotent.alreadyProcessed("domain-events", 0, 5L)).thenReturn(false);

        consumer.onEvent(rec, "domain-events", 0, 5L);

        verify(inventoryProjector).onStockReserved(any());
        verify(idempotent).markProcessed("domain-events", 0, 5L);
    }

    @Test
    void semTopicPartitionOffset_naoExecutaIdempotencia() throws Exception {
        // topic/partition/offset nulos => não consulta nem marca idempotente
        String et = DomainEventType.PRODUCT_UPDATED.value();
        String json = "{\"eventType\":\"" + et + "\",\"payload\":{\"productId\":\"11111111-1111-1111-1111-111111111111\"}}";
        ConsumerRecord<String, Object> rec = new ConsumerRecord<>("domain-events", 0, 0L, "key", json);

        consumer.onEvent(rec, null, null, null);

        verify(productProjector).onProductUpdated(any());
        verifyNoInteractions(idempotent);
    }
}
