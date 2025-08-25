package com.mssys.retail.command.application.mappings;

import java.time.Clock;
import java.time.Instant;
import java.util.Objects;

import com.mssys.retail.command.infra.persistence.entity.WarehouseEntity;
import com.mssys.retail.command.infra.vo.Address;
import com.mssys.retail.command.infra.vo.PhoneNumber;
import com.mssys.retail.shared.events.WarehouseCreatedEvent;
import com.mssys.retail.shared.events.WarehouseDeletedEvent;
import com.mssys.retail.shared.events.WarehouseUpdatedEvent;

public final class WarehouseMapping {

    public static WarehouseUpdatedEvent toUpdatedEvent(WarehouseEntity entity) {
        return toUpdatedEvent(entity, Clock.systemUTC());
    }

    static WarehouseUpdatedEvent toUpdatedEvent(WarehouseEntity entity, Clock clock) {
        Objects.requireNonNull(entity, "entity must not be null");

        Address address = entity.getAddress();
        PhoneNumber phone = entity.getPhone();

        return WarehouseUpdatedEvent.builder()
                .warehouseId(entity.getId())
                .name(entity.getName())
                .city(address != null ? address.getCity() : null)
                .street(address != null ? address.getStreet() : null)
                .state(address != null ? address.getState() : null)
                .country(address != null ? address.getCountry() : null)
                .postalCode(address != null ? address.getPostalCode() : null)
                .phone(phone != null ? phone.getValue() : null)
                .occurredAt(Instant.now(clock))
                .build();
    }

    public static WarehouseCreatedEvent toCreatedEvent(WarehouseEntity entity) {
        return toCreatedEvent(entity, Clock.systemUTC());
    }

    static WarehouseCreatedEvent toCreatedEvent(WarehouseEntity entity, Clock clock) {
        Objects.requireNonNull(entity, "entity must not be null");

        Address address = entity.getAddress();
        PhoneNumber phone = entity.getPhone();

        return WarehouseCreatedEvent.builder()
                .warehouseId(entity.getId())
                .name(entity.getName())
                .city(address != null ? address.getCity() : null)
                .street(address != null ? address.getStreet() : null)
                .state(address != null ? address.getState() : null)
                .country(address != null ? address.getCountry() : null)
                .postalCode(address != null ? address.getPostalCode() : null)
                .phone(phone != null ? phone.getValue() : null)
                .occurredAt(Instant.now(clock))
                .build();
    }

    public static WarehouseDeletedEvent toDeletedEvent(WarehouseEntity entity) {
        Objects.requireNonNull(entity, "entity must not be null");
        return WarehouseDeletedEvent.builder()
                .warehouseId(entity.getId()).build();
    }
}