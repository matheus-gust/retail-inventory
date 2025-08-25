package com.mssys.retail.command.infra.persistence.entity;

import com.mssys.retail.command.infra.vo.Address;
import com.mssys.retail.command.infra.vo.PhoneNumber;
import com.mssys.retail.shared.events.WarehouseUpdatedEvent;
import jakarta.persistence.*;
import lombok.*;

import java.time.Clock;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "warehouse", indexes = {
        @Index(name = "idx_warehouse_city",  columnList = "address_city"),
        @Index(name = "idx_warehouse_state", columnList = "address_state")
})
public class WarehouseEntity {

    @Id
    private UUID id;

    @Column(name = "name", nullable = false, length = 200)
    private String name;

    @Embedded
    private Address address;

    @Embedded
    private PhoneNumber phone;

    public static WarehouseUpdatedEvent toEvent(WarehouseEntity entity) {
        return toEvent(entity, Clock.systemUTC());
    }

    private static WarehouseUpdatedEvent toEvent(WarehouseEntity entity, Clock clock) {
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
}
