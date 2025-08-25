package com.mssys.retail.shared.events;

import lombok.Builder;
import lombok.Data;
import lombok.Value;
import lombok.extern.jackson.Jacksonized;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@Jacksonized
public class ProductCreatedEvent {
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
