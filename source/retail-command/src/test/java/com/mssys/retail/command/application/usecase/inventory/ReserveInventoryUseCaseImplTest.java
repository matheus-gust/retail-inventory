package com.mssys.retail.command.application.usecase.inventory;

import com.mssys.retail.command.application.CommandBusinessException;
import com.mssys.retail.command.application.command.inventory.ReserveInventoryCommand;
import com.mssys.retail.command.application.mappings.InventoryMapping;
import com.mssys.retail.command.application.ports.in.messaging.DomainEventPublisher;
import com.mssys.retail.command.infra.persistence.entity.InventoryEntity;
import com.mssys.retail.command.infra.persistence.entity.ProductEntity;
import com.mssys.retail.command.infra.persistence.entity.WarehouseEntity;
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
class ReserveInventoryUseCaseImplTest {

    @Mock private InventoryJpaRepository inventoryRepo;
    @Mock private ProductJpaRepository productRepo;
    @Mock private WarehouseJpaRepository warehouseRepo;
    @Mock private DomainEventPublisher publisher;

    @InjectMocks private ReserveInventoryUseCaseImpl useCase;

    private InventoryEntity inv(UUID prodId, UUID whId, int avail, int reserved) {
        InventoryEntity e = new InventoryEntity();
        e.setId(UUID.randomUUID());
        ProductEntity p = new ProductEntity(); p.setId(prodId);
        WarehouseEntity w = new WarehouseEntity(); w.setId(whId);
        e.setProduct(p); e.setWarehouse(w);
        e.setQuantityAvailable(new Quantity(avail));
        e.setQuantityReserved(new Quantity(reserved));
        return e;
    }

    @Test
    void handle_happyPath_updatesAndPublishes() {
        UUID productId = UUID.randomUUID();
        UUID warehouseId = UUID.randomUUID();

        InventoryEntity inventory = inv(productId, warehouseId, 10, 2);
        ProductEntity product = new ProductEntity(); product.setId(productId);
        WarehouseEntity warehouse = new WarehouseEntity(); warehouse.setId(warehouseId);

        when(inventoryRepo.findByProductIdAndWarehouseId(productId, warehouseId))
                .thenReturn(Optional.of(inventory));
        when(productRepo.findById(productId)).thenReturn(Optional.of(product));
        when(warehouseRepo.findById(warehouseId)).thenReturn(Optional.of(warehouse));

        int qty = 4;

        InventoryReservedEvent payload = mock(InventoryReservedEvent.class);
        @SuppressWarnings("unchecked")
        DomainEvent<InventoryReservedEvent> event = mock(DomainEvent.class);

        try (MockedStatic<InventoryMapping> map = mockStatic(InventoryMapping.class);
             MockedStatic<DomainEventFactory> def = mockStatic(DomainEventFactory.class)) {

            map.when(() -> InventoryMapping.toReservedEvent(inventory, product, warehouse, qty))
                    .thenReturn(payload);
            def.when(() -> DomainEventFactory.wrap(DomainEventType.STOCK_RESERVED, inventory.getId(), payload))
                    .thenReturn(event);

            UUID result = useCase.handle(new ReserveInventoryCommand(productId, warehouseId, qty));

            assertEquals(inventory.getId(), result);
            assertEquals(6, inventory.getQuantityAvailable().getValue());
            assertEquals(6, inventory.getQuantityReserved().getValue());

            verify(inventoryRepo).save(inventory);
            verify(publisher).publish(event);
        }
    }

    @Test
    void handle_insufficientAvailable_throws() {
        UUID p = UUID.randomUUID(), w = UUID.randomUUID();
        when(inventoryRepo.findByProductIdAndWarehouseId(p, w))
                .thenReturn(Optional.of(inv(p, w, 1, 0)));
        when(productRepo.findById(p)).thenReturn(Optional.of(new ProductEntity()));
        when(warehouseRepo.findById(w)).thenReturn(Optional.of(new WarehouseEntity()));

        assertThrows(CommandBusinessException.class,
                () -> useCase.handle(new ReserveInventoryCommand(p, w, 2)));
        verify(inventoryRepo, never()).save(any());
        verifyNoInteractions(publisher);
    }

    @Test
    void handle_invalidQuantity_throws() {
        assertThrows(CommandBusinessException.class,
                () -> useCase.handle(new ReserveInventoryCommand(UUID.randomUUID(), UUID.randomUUID(), 0)));
    }
}
