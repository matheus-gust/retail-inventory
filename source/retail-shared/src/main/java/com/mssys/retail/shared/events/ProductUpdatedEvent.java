package com.mssys.retail.shared.events;

import lombok.Builder;
import lombok.Value;
import lombok.extern.jackson.Jacksonized;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Value
@Builder
@Jacksonized
public class ProductUpdatedEvent {
    UUID productId;
    String sku;
    String name;
    String category;
    BigDecimal price;
    String brand;
    String model;
    String ean;
    Instant occurredAt;
}
