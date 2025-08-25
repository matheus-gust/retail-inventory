package com.mssys.retail.command.application.usecase.inventory;

import com.mssys.retail.command.application.CommandBusinessException;
import com.mssys.retail.command.application.command.inventory.CancelReservationCommand;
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
class CancelReservationUseCaseImplTest {

    @Mock private InventoryJpaRepository inventoryRepo;
    @Mock private ProductJpaRepository productRepo;
    @Mock private WarehouseJpaRepository warehouseRepo;
    @Mock private DomainEventPublisher publisher;

    @InjectMocks private CancelReservationUseCaseImpl useCase;

    private InventoryEntity inv(UUID prodId, UUID whId, int avail, int res) {
        InventoryEntity e = new InventoryEntity();
        e.setId(UUID.randomUUID());
        ProductEntity p = new ProductEntity(); p.setId(prodId);
        WarehouseEntity w = new WarehouseEntity(); w.setId(whId);
        e.setProduct(p); e.setWarehouse(w);
        e.setQuantityAvailable(new Quantity(avail));
        e.setQuantityReserved(new Quantity(res));
        return e;
    }

    @Test
    void handle_happyPath_updatesAndPublishes() {
        UUID productId = UUID.randomUUID();
        UUID warehouseId = UUID.randomUUID();
        int q = 5;

        ProductEntity product = new ProductEntity(); product.setId(productId);
        WarehouseEntity warehouse = new WarehouseEntity(); warehouse.setId(warehouseId);
        InventoryEntity inventory = inv(productId, warehouseId, 10, 8);

        when(productRepo.findById(productId)).thenReturn(Optional.of(product));
        when(warehouseRepo.findById(warehouseId)).thenReturn(Optional.of(warehouse));
        when(inventoryRepo.findByProductIdAndWarehouseId(productId, warehouseId))
                .thenReturn(Optional.of(inventory));

        InventoryReservationCanceledEvent payload = mock(InventoryReservationCanceledEvent.class);
        @SuppressWarnings("unchecked")
        DomainEvent<InventoryReservationCanceledEvent> event = mock(DomainEvent.class);

        try (MockedStatic<InventoryMapping> map = mockStatic(InventoryMapping.class);
             MockedStatic<DomainEventFactory> def = mockStatic(DomainEventFactory.class)) {

            map.when(() -> InventoryMapping.toReservationCanceledEvent(inventory, product, warehouse, q))
                    .thenReturn(payload);
            def.when(() -> DomainEventFactory.wrap(DomainEventType.STOCK_RELEASED, inventory.getId(), payload))
                    .thenReturn(event);

            UUID result = useCase.handle(new CancelReservationCommand(productId, warehouseId, q));

            assertEquals(inventory.getId(), result);
            assertEquals(15, inventory.getQuantityAvailable().getValue());
            assertEquals(3, inventory.getQuantityReserved().getValue());

            verify(inventoryRepo).save(inventory);
            verify(publisher).publish(event);
        }
    }

    @Test
    void handle_insufficientReserved_throws() {
        UUID productId = UUID.randomUUID();
        UUID warehouseId = UUID.randomUUID();

        when(productRepo.findById(productId)).thenReturn(Optional.of(new ProductEntity()));
        when(warehouseRepo.findById(warehouseId)).thenReturn(Optional.of(new WarehouseEntity()));
        when(inventoryRepo.findByProductIdAndWarehouseId(productId, warehouseId))
                .thenReturn(Optional.of(inv(productId, warehouseId, 10, 2)));

        assertThrows(CommandBusinessException.class,
                () -> useCase.handle(new CancelReservationCommand(productId, warehouseId, 3)));
        verify(inventoryRepo, never()).save(any());
    }

    @Test
    void handle_invalidQuantity_throws() {
        assertThrows(CommandBusinessException.class,
                () -> useCase.handle(new CancelReservationCommand(UUID.randomUUID(), UUID.randomUUID(), 0)));
    }
}
