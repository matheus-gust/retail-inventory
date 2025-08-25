package com.mssys.retail.query.infra.projector.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.mssys.retail.query.domain.model.InventoryActivityView;
import com.mssys.retail.query.domain.model.InventoryView;
import com.mssys.retail.query.domain.model.ProductView;
import com.mssys.retail.query.infra.projector.BaseProjector;
import com.mssys.retail.query.infra.projector.InventoryProjector;
import com.mssys.retail.query.infra.persistence.repository.InventoryActivityJpa;
import com.mssys.retail.query.infra.persistence.repository.InventoryViewJpa;
import com.mssys.retail.query.infra.persistence.repository.ProductViewJpa;
import com.mssys.retail.shared.events.*;
import com.mssys.retail.shared.exceptions.DomainException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class InventoryProjectorImpl extends BaseProjector implements InventoryProjector {

    private final InventoryViewJpa inventoryRepo;
    private final ProductViewJpa productRepo;
    private final InventoryActivityJpa activityRepo;

    @Override
    @Transactional
    public void onStockReserved(JsonNode evt) {

        InventoryReservedEvent event = null;
        try {
            event = evt.isTextual()
                    ? om.readValue(evt.asText(), InventoryReservedEvent.class)
                    : om.treeToValue(evt, InventoryReservedEvent.class);
        } catch (JsonProcessingException e) {
            throw new DomainException("Falha ao serializar mensagem " + evt.asText());
        }

        String sku = event.getSku();
        UUID wh = event.getWarehouseId();
        Integer qty = event.getQuantity();

        InventoryView v = loadOrCreate(sku, wh);
        v.setQuantityReserved(safeAdd(v.getQuantityReserved(), qty));
        inventoryRepo.save(v);

        appendActivity("STOCK_RESERVED", sku, v.getProductId(), wh, 0, qty, instantToLocalDateTime(event.getOccurredAt()));
    }

    @Override
    @Transactional
    public void onStockReleased(JsonNode evt) {

        InventoryRestockedEvent event = null;
        try {
            event = evt.isTextual()
                    ? om.readValue(evt.asText(), InventoryRestockedEvent.class)
                    : om.treeToValue(evt, InventoryRestockedEvent.class);
        } catch (JsonProcessingException e) {
            throw new DomainException("Falha ao serializar mensagem " + evt.asText());
        }

        String sku = event.getSku();
        UUID wh = event.getWarehouseId();
        Integer qty = event.getQuantity();

        InventoryView v = loadOrCreate(sku, wh);
        v.setQuantityReserved(safeSub(v.getQuantityReserved(), qty));
        inventoryRepo.save(v);

        appendActivity("STOCK_RELEASED", sku, v.getProductId(), wh, 0, -qty, instantToLocalDateTime(event.getOccurredAt()));
    }

    @Override
    @Transactional
    public void onStockReplenished(JsonNode evt) {

        InventoryRestockedEvent event = null;
        try {
            event = evt.isTextual()
                    ? om.readValue(evt.asText(), InventoryRestockedEvent.class)
                    : om.treeToValue(evt, InventoryRestockedEvent.class);
        } catch (JsonProcessingException e) {
            throw new DomainException("Falha ao serializar mensagem " + evt.asText());
        }

        String sku = event.getSku();
        UUID wh = event.getWarehouseId();
        Integer qty = event.getQuantity();

        InventoryView v = loadOrCreate(sku, wh);
        v.setQuantityAvailable(safeAdd(v.getQuantityAvailable(), qty));
        v.setLastRestockDate(instantToLocalDateTime(event.getOccurredAt()));
        inventoryRepo.save(v);

        appendActivity("STOCK_REPLENISHED", sku, v.getProductId(), wh, qty, 0, v.getLastRestockDate());
    }

    @Override
    @Transactional
    public void onInventoryAdjusted(JsonNode evt) {

        InventoryAdjustedEvent event = null;
        try {
            event = evt.isTextual()
                    ? om.readValue(evt.asText(), InventoryAdjustedEvent.class)
                    : om.treeToValue(evt, InventoryAdjustedEvent.class);
        } catch (JsonProcessingException e) {
            throw new DomainException("Falha ao serializar mensagem " + evt.asText());
        }

        String sku = event.getSku();
        UUID wh = event.getWarehouseId();

        Integer dDamaged = event.getQuantityDamaged();

        InventoryView v = loadOrCreate(sku, wh);
        v.setQuantityAvailable(safeAdd(v.getQuantityAvailable(), dDamaged * -1));
        v.setQuantityDamaged(safeAdd(v.getQuantityDamaged(), dDamaged));

        inventoryRepo.save(v);

        appendActivity("INVENTORY_ADJUSTED", sku, v.getProductId(), wh, dDamaged, 0, instantToLocalDateTime(event.getOccurredAt()));
    }

    @Override
    @Transactional
    public void onInventorySaleRegistered(JsonNode evt) {
        InventorySaleRegisteredEvent event = null;

        try {
            event = evt.isTextual()
                    ? om.readValue(evt.asText(), InventorySaleRegisteredEvent.class)
                    : om.treeToValue(evt, InventorySaleRegisteredEvent.class);
        } catch (JsonProcessingException e) {
            throw new DomainException("Falha ao serializar mensagem " + evt.asText());
        }

        String sku = event.getSku();
        UUID wh = event.getWarehouseId();
        Integer qty = event.getQuantity();

        InventoryView v = loadOrCreate(sku, wh);

        Integer reserved = v.getQuantityReserved() == null ? 0 : v.getQuantityReserved();
        int consumeFromReserved = Math.min(reserved, qty);
        int remaining = qty - consumeFromReserved;

        v.setQuantityReserved(safeSub(v.getQuantityReserved(), consumeFromReserved));
        if (remaining > 0) {
            v.setQuantityAvailable(safeSub(v.getQuantityAvailable(), remaining));
        }
        v.setLastSaleDate(instantToLocalDateTime(event.getOccurredAt()));
        inventoryRepo.save(v);

        appendActivity("INVENTORY_SALE_REGISTERED", sku, v.getProductId(), wh,
                remaining == 0 ? 0 : -remaining,
                consumeFromReserved == 0 ? 0 : -consumeFromReserved,
                v.getLastSaleDate());
    }

    @Override
    @Transactional
    public void onInventoryThresholdsSet(JsonNode evt) {
        InventoryThresholdsSetEvent event = null;

        try {
            event = evt.isTextual()
                    ? om.readValue(evt.asText(), InventoryThresholdsSetEvent.class)
                    : om.treeToValue(evt, InventoryThresholdsSetEvent.class);
        } catch (JsonProcessingException e) {
            throw new DomainException("Falha ao serializar mensagem " + evt.asText());
        }

        String sku = event.getProductSku();
        UUID wh = event.getWarehouseId();
        Integer min = event.getMinimumStockLevel();
        Integer max = event.getMaximumStockLevel();

        var when = instantToLocalDateTime(event.getOccurredAt());

        InventoryView v = loadOrCreate(sku, wh);
        if (min != null) v.setMinimumStockLevel(min);
        if (max != null) v.setMaximumStockLevel(max);
        inventoryRepo.save(v);

        appendActivity("INVENTORY_THRESHOLDS_SET", sku, v.getProductId(), wh, 0, 0, when);
    }

    @Override
    @Transactional
    public void onInventoryMoved(JsonNode evt) {

        InventoryMovedEvent event = null;

        try {
            event = evt.isTextual()
                    ? om.readValue(evt.asText(), InventoryMovedEvent.class)
                    : om.treeToValue(evt, InventoryMovedEvent.class);
        } catch (JsonProcessingException e) {
            throw new DomainException("Falha ao serializar mensagem " + evt.asText());
        }

        String sku = event.getSku();
        UUID fromWh = event.getFromWarehouseId();
        UUID toWh = event.getToWarehouseId();
        Integer qty = event.getQuantityMoved();
        var when = instantToLocalDateTime(event.getOccurredAt());

        if (fromWh != null) {
            InventoryView src = loadOrCreate(sku, fromWh);
            src.setQuantityAvailable(safeSub(src.getQuantityAvailable(), qty));
            inventoryRepo.save(src);
            appendActivity("INVENTORY_MOVED_OUT", sku, src.getProductId(), fromWh, -qty, 0, when);
        }

        if (toWh != null) {
            InventoryView dst = loadOrCreate(sku, toWh);
            dst.setQuantityAvailable(safeAdd(dst.getQuantityAvailable(), qty));
            dst.setLastRestockDate(when);
            inventoryRepo.save(dst);
            appendActivity("INVENTORY_MOVED_IN", sku, dst.getProductId(), toWh, qty, 0, when);
        }
    }


    private InventoryView loadOrCreate(String sku, UUID warehouseId) {
        return inventoryRepo.findBySkuAndWarehouse(sku, warehouseId)
                .orElseGet(() -> {
                    UUID productId = findProductIdBySku(sku);
                    return InventoryView.builder()
                            .id(UUID.randomUUID())
                            .productId(productId)
                            .productSku(sku)
                            .warehouseId(warehouseId)
                            .quantityAvailable(0)
                            .quantityReserved(0)
                            .quantityDamaged(0)
                            .status(InventoryView.Status.ACTIVE)
                            .build();
                });
    }

    private UUID findProductIdBySku(String sku) {
        return productRepo.findBySku(sku)
                .map(ProductView::getId)
                .orElse(null);
    }

    private void appendActivity(String type, String sku, UUID productId, UUID wh,
                                Integer deltaAvail, Integer deltaRes, LocalDateTime when) {
        InventoryActivityView a = InventoryActivityView.builder()
                .id(UUID.randomUUID())
                .eventType(type)
                .productId(productId)
                .productSku(sku)
                .warehouseId(wh)
                .deltaAvailable(deltaAvail)
                .deltaReserved(deltaRes)
                .occurredAt(when != null ? when : LocalDateTime.now())
                .build();
        activityRepo.save(a);
    }

}
