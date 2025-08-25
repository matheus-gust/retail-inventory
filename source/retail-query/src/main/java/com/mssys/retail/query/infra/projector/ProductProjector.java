package com.mssys.retail.query.infra.projector;

import com.fasterxml.jackson.databind.JsonNode;

public interface ProductProjector {
    void onProductCreated(JsonNode evt);
    void onProductUpdated(JsonNode evt);
    void onProductDeleted(JsonNode evt);
}
