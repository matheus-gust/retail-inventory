package com.mssys.retail.shared.events;

import lombok.Builder;
import lombok.Data;
import lombok.extern.jackson.Jacksonized;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@Jacksonized
public class ProductDeletedEvent {
    UUID productId;
}
