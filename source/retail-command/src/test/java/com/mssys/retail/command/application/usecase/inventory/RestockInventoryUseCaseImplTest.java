package com.mssys.retail.command.application.usecase.inventory;

import com.mssys.retail.command.application.CommandBusinessException;
import com.mssys.retail.command.application.command.inventory.RestockInventoryCommand;
import com.mssys.retail.command.application.mappings.InventoryMapping;
import com.mssys.retail.command.application.ports.in.messaging.DomainEventPublisher;
import com.mssys.retail.command.infra.persistence.entity.*;
import com.mssys.retail.command.infra.persistence.repository.InventoryJpaRepository;
import com.mssys.retail.command.infra.persistence.repository.ProductJpaRepository;
import com.mssys.retail.command.infra.persistence.repository.WarehouseJpaRepository;
import com.mssys.retail.command.infra.vo.Quantity;
import com.mssys.retail.shared.events.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RestockInventoryUseCaseImplTest {

    @Mock private InventoryJpaRepository inventoryRepo;
    @Mock private ProductJpaRepository productRepo;
    @Mock private WarehouseJpaRepository warehouseRepo;
    @Mock private DomainEventPublisher publisher;

    @InjectMocks private RestockInventoryUseCaseImpl useCase;

    private InventoryEntity inv(ProductEntity p, WarehouseEntity w, int avail) {
        InventoryEntity e = new InventoryEntity();
        e.setId(UUID.randomUUID());
        e.setProduct(p); e.setWarehouse(w);
        e.setQuantityAvailable(new Quantity(avail));
        e.setQuantityReserved(new Quantity(0));
        e.setQuantityDamaged(new Quantity(0));
        e.setMinimumStockLevel(new Quantity(0));
        e.setMaximumStockLevel(new Quantity(1000));
        e.setStatus(Status.ACTIVE);
        return e;
    }

    @Test
    void handle_existingInventory_addsQuantityAndPublishes() {
        UUID p = UUID.randomUUID(), w = UUID.randomUUID();
        int add = 7;

        ProductEntity product = new ProductEntity(); product.setId(p);
        WarehouseEntity wh = new WarehouseEntity(); wh.setId(w);
        InventoryEntity inventory = inv(product, wh, 5);

        when(productRepo.findById(p)).thenReturn(Optional.of(product));
        when(warehouseRepo.findById(w)).thenReturn(Optional.of(wh));
        when(inventoryRepo.findByProductIdAndWarehouseId(p, w)).thenReturn(Optional.of(inventory));

        InventoryRestockedEvent payload = mock(InventoryRestockedEvent.class);
        @SuppressWarnings("unchecked")
        DomainEvent<InventoryRestockedEvent> event = mock(DomainEvent.class);

        try (MockedStatic<InventoryMapping> map = mockStatic(InventoryMapping.class);
             MockedStatic<DomainEventFactory> def = mockStatic(DomainEventFactory.class)) {

            map.when(() -> InventoryMapping.toRestockedEvent(inventory, product, wh, add))
                    .thenReturn(payload);
            def.when(() -> DomainEventFactory.wrap(DomainEventType.STOCK_REPLENISHED, inventory.getId(), payload))
                    .thenReturn(event);

            UUID result = useCase.handle(new RestockInventoryCommand(p, w, add, null, null, null));

            assertEquals(inventory.getId(), result);
            assertEquals(12, inventory.getQuantityAvailable().getValue());
            verify(inventoryRepo).save(inventory);
            verify(publisher).publish(event);
        }
    }

    @Test
    void handle_newInventory_createsAndPublishes() {
        UUID p = UUID.randomUUID(), w = UUID.randomUUID();
        ProductEntity product = new ProductEntity(); product.setId(p);
        WarehouseEntity wh = new WarehouseEntity(); wh.setId(w);

        when(productRepo.findById(p)).thenReturn(Optional.of(product));
        when(warehouseRepo.findById(w)).thenReturn(Optional.of(wh));
        when(inventoryRepo.findByProductIdAndWarehouseId(p, w)).thenReturn(Optional.empty());

        InventoryRestockedEvent payload = mock(InventoryRestockedEvent.class);
        @SuppressWarnings("unchecked")
        DomainEvent<InventoryRestockedEvent> event = mock(DomainEvent.class);

        try (MockedStatic<InventoryMapping> map = mockStatic(InventoryMapping.class);
             MockedStatic<DomainEventFactory> def = mockStatic(DomainEventFactory.class)) {

            map.when(() -> InventoryMapping.toRestockedEvent(any(InventoryEntity.class), eq(product), eq(wh), eq(3)))
                    .thenReturn(payload);
            def.when(() -> DomainEventFactory.wrap(eq(DomainEventType.STOCK_REPLENISHED), any(UUID.class), eq(payload)))
                    .thenReturn(event);

            UUID result = useCase.handle(new RestockInventoryCommand(p, w, 3, null, null, null));
            assertNotNull(result);
            verify(inventoryRepo).save(any(InventoryEntity.class));
            verify(publisher).publish(event);
        }
    }

    @Test
    void handle_invalidQuantity_throws() {
        assertThrows(CommandBusinessException.class,
                () -> useCase.handle(new RestockInventoryCommand(UUID.randomUUID(), UUID.randomUUID(), 0, null, null, null)));
    }
}
