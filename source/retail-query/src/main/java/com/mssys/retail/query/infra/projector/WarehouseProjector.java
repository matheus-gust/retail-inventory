package com.mssys.retail.query.infra.projector;

import com.fasterxml.jackson.databind.JsonNode;

public interface WarehouseProjector {
    void onWarehouseCreated(JsonNode evt);

    void onWarehouseUpdated(JsonNode evt);

    void onWarehouseDeleted(JsonNode evt);
}
