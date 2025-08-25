package com.mssys.retail.command.application.usecase.inventory;

import com.mssys.retail.command.application.CommandBusinessException;
import com.mssys.retail.command.application.command.inventory.MoveStockCommand;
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
class MoveStockUseCaseImplTest {

    @Mock private InventoryJpaRepository inventoryRepo;
    @Mock private ProductJpaRepository productRepo;
    @Mock private WarehouseJpaRepository warehouseRepo;
    @Mock private DomainEventPublisher publisher;

    @InjectMocks private MoveStockUseCaseImpl useCase;

    private InventoryEntity inv(UUID prodId, UUID whId, int avail) {
        InventoryEntity e = new InventoryEntity();
        e.setId(UUID.randomUUID());
        ProductEntity p = new ProductEntity(); p.setId(prodId);
        WarehouseEntity w = new WarehouseEntity(); w.setId(whId);
        e.setProduct(p); e.setWarehouse(w);
        e.setQuantityAvailable(new Quantity(avail));
        e.setQuantityReserved(new Quantity(0));
        e.setQuantityDamaged(new Quantity(0));
        e.setMinimumStockLevel(new Quantity(0));
        e.setMaximumStockLevel(new Quantity(Integer.MAX_VALUE));
        e.setStatus(Status.ACTIVE);
        return e;
    }

    @Test
    void handle_happyPath_existingDestination_updatesBothAndPublishes() {
        UUID prod = UUID.randomUUID();
        UUID fromWh = UUID.randomUUID();
        UUID toWh = UUID.randomUUID();

        InventoryEntity from = inv(prod, fromWh, 20);
        InventoryEntity to = inv(prod, toWh, 5);

        when(inventoryRepo.findByProductIdAndWarehouseId(prod, fromWh)).thenReturn(Optional.of(from));
        when(inventoryRepo.findByProductIdAndWarehouseId(prod, toWh)).thenReturn(Optional.of(to));

        InventoryMovedEvent payload = mock(InventoryMovedEvent.class);
        @SuppressWarnings("unchecked")
        DomainEvent<InventoryMovedEvent> event = mock(DomainEvent.class);

        try (MockedStatic<InventoryMapping> map = mockStatic(InventoryMapping.class);
             MockedStatic<DomainEventFactory> def = mockStatic(DomainEventFactory.class)) {

            map.when(() -> InventoryMapping.toMovedEvent(to.getProduct(), from.getWarehouse(), to.getWarehouse(), 7))
                    .thenReturn(payload);
            def.when(() -> DomainEventFactory.wrap(DomainEventType.INVENTORY_MOVED, to.getId(), payload))
                    .thenReturn(event);

            UUID result = useCase.handle(new MoveStockCommand(prod, fromWh, toWh, 7, null, null, null));

            assertEquals(to.getId(), result);
            assertEquals(13, from.getQuantityAvailable().getValue());
            assertEquals(12, to.getQuantityAvailable().getValue());

            verify(inventoryRepo, times(2)).save(any(InventoryEntity.class));
            verify(publisher).publish(event);
        }
    }

    @Test
    void handle_destinationNotExists_createsAndPublishes() {
        UUID prod = UUID.randomUUID();
        UUID fromWh = UUID.randomUUID();
        UUID toWh = UUID.randomUUID();

        InventoryEntity from = inv(prod, fromWh, 10);
        when(inventoryRepo.findByProductIdAndWarehouseId(prod, fromWh)).thenReturn(Optional.of(from));
        when(inventoryRepo.findByProductIdAndWarehouseId(prod, toWh)).thenReturn(Optional.empty());

        ProductEntity product = new ProductEntity(); product.setId(prod);
        WarehouseEntity toWarehouse = new WarehouseEntity(); toWarehouse.setId(toWh);

        when(productRepo.findById(prod)).thenReturn(Optional.of(product));
        when(warehouseRepo.findById(toWh)).thenReturn(Optional.of(toWarehouse));

        InventoryMovedEvent payload = mock(InventoryMovedEvent.class);
        @SuppressWarnings("unchecked")
        DomainEvent<InventoryMovedEvent> event = mock(DomainEvent.class);

        try (MockedStatic<InventoryMapping> map = mockStatic(InventoryMapping.class);
             MockedStatic<DomainEventFactory> def = mockStatic(DomainEventFactory.class)) {

            map.when(() -> InventoryMapping.toMovedEvent(product, from.getWarehouse(), toWarehouse, 4))
                    .thenReturn(payload);

            def.when(() -> DomainEventFactory.wrap(
                    eq(DomainEventType.INVENTORY_MOVED),
                    any(UUID.class),
                    eq(payload)
            )).thenReturn(event);

            UUID result = useCase.handle(new MoveStockCommand(prod, fromWh, toWh, 4, null, null, null));

            assertNotNull(result);
            assertEquals(6, from.getQuantityAvailable().getValue());
            verify(inventoryRepo, times(2)).save(any(InventoryEntity.class));
            verify(publisher).publish(event);
        }

    }

    @Test
    void handle_sameOriginAndDestination_throws() {
        UUID prod = UUID.randomUUID();
        UUID wh = UUID.randomUUID();
        assertThrows(CommandBusinessException.class,
                () -> useCase.handle(new MoveStockCommand(prod, wh, wh, 1, null, null, null)));
    }

    @Test
    void handle_insufficientOrigin_throws() {
        UUID prod = UUID.randomUUID();
        UUID fromWh = UUID.randomUUID();
        UUID toWh = UUID.randomUUID();

        when(inventoryRepo.findByProductIdAndWarehouseId(prod, fromWh))
                .thenReturn(Optional.of(inv(prod, fromWh, 2)));

        assertThrows(CommandBusinessException.class,
                () -> useCase.handle(new MoveStockCommand(prod, fromWh, toWh, 3, null, null, null)));
        verify(inventoryRepo, never()).save(any());
    }
}
