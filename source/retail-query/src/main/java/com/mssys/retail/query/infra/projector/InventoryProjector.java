package com.mssys.retail.query.infra.projector;

import com.fasterxml.jackson.databind.JsonNode;

public interface InventoryProjector {
    void onInventoryAdjusted(JsonNode evt);
    void onStockReserved(JsonNode evt);
    void onStockReleased(JsonNode evt);
    void onStockReplenished(JsonNode evt);
    void onInventorySaleRegistered(JsonNode evt);
    void onInventoryThresholdsSet(JsonNode evt);
    void onInventoryMoved(JsonNode evt);
}
