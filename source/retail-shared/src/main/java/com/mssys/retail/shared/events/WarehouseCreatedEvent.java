package com.mssys.retail.shared.events;

import lombok.Builder;
import lombok.Value;
import lombok.extern.jackson.Jacksonized;

import java.time.Instant;
import java.util.UUID;

@Value
@Builder
@Jacksonized
public class WarehouseCreatedEvent {
    UUID warehouseId;
    String name;
    String city;
    String street;
    String state;
    String country;
    String postalCode;
    String phone;
    Instant occurredAt;
}
