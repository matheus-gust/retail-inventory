package com.mssys.retail.command.application.mappings;

import com.mssys.retail.command.infra.persistence.entity.WarehouseEntity;
import com.mssys.retail.command.infra.vo.Address;
import com.mssys.retail.command.infra.vo.PhoneNumber;
import com.mssys.retail.shared.events.WarehouseCreatedEvent;
import com.mssys.retail.shared.events.WarehouseDeletedEvent;
import com.mssys.retail.shared.events.WarehouseUpdatedEvent;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class WarehouseMappingTest {

    private static final Instant FIXED = Instant.parse("2024-02-03T04:05:06Z");
    private static final Clock FIXED_CLOCK = Clock.fixed(FIXED, ZoneOffset.UTC);

    private WarehouseEntity wh(UUID id, boolean withAddress, boolean withPhone) {
        WarehouseEntity w = new WarehouseEntity();
        w.setId(id);
        w.setName("Centro SP");
        if (withAddress)
            w.setAddress(Address.builder()
                    .street("Rua A, 123")
                    .city("São Paulo")
                    .state("SP")
                    .country("BR")
                    .postalCode("01000-000")
                    .build());
        if (withPhone) w.setPhone(new PhoneNumber("+55 11 99999-0000"));
        return w;
    }

    @Test
    void toUpdatedEvent_withClock_mapsAll_andFixedOccurredAt() {
        UUID id = UUID.randomUUID();
        WarehouseUpdatedEvent evt = WarehouseMapping.toUpdatedEvent(wh(id, true, true), FIXED_CLOCK);

        assertEquals(id, evt.getWarehouseId());
        assertEquals("Centro SP", evt.getName());
        assertEquals("São Paulo", evt.getCity());
        assertEquals("Rua A, 123", evt.getStreet());
        assertEquals("SP", evt.getState());
        assertEquals("BR", evt.getCountry());
        assertEquals("01000-000", evt.getPostalCode());
        assertEquals("+5511999990000", evt.getPhone());
        assertEquals(FIXED, evt.getOccurredAt());
    }

    @Test
    void toCreatedEvent_withNullAddressAndPhone_mapsNulls() {
        UUID id = UUID.randomUUID();
        WarehouseCreatedEvent evt = WarehouseMapping.toCreatedEvent(wh(id, false, false), FIXED_CLOCK);
        assertEquals(id, evt.getWarehouseId());
        assertNull(evt.getCity());
        assertNull(evt.getStreet());
        assertNull(evt.getState());
        assertNull(evt.getCountry());
        assertNull(evt.getPostalCode());
        assertNull(evt.getPhone());
        assertEquals(FIXED, evt.getOccurredAt());
    }

    @Test
    void toDeletedEvent_setsIdOnly() {
        UUID id = UUID.randomUUID();
        WarehouseDeletedEvent evt = WarehouseMapping.toDeletedEvent(wh(id, true, true));
        assertEquals(id, evt.getWarehouseId());
    }

    @Test
    void nullEntity_throwsNPE() {
        assertThrows(NullPointerException.class, () -> WarehouseMapping.toUpdatedEvent(null, FIXED_CLOCK));
        assertThrows(NullPointerException.class, () -> WarehouseMapping.toCreatedEvent(null, FIXED_CLOCK));
        assertThrows(NullPointerException.class, () -> WarehouseMapping.toDeletedEvent(null));
    }
}
