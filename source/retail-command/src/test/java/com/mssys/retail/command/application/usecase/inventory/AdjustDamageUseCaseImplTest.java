package com.mssys.retail.command.application.usecase.inventory;

import com.mssys.retail.command.application.CommandBusinessException;
import com.mssys.retail.command.application.command.inventory.AdjustDamageCommand;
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
class AdjustDamageUseCaseImplTest {

    @Mock private InventoryJpaRepository inventoryRepo;
    @Mock private ProductJpaRepository productRepo;
    @Mock private WarehouseJpaRepository warehouseRepo;
    @Mock private DomainEventPublisher publisher;

    @InjectMocks private AdjustDamageUseCaseImpl useCase;

    private InventoryEntity inv(UUID prodId, UUID whId, int avail, int res, int dmg) {
        InventoryEntity e = new InventoryEntity();
        e.setId(UUID.randomUUID());
        ProductEntity p = new ProductEntity(); p.setId(prodId);
        WarehouseEntity w = new WarehouseEntity(); w.setId(whId);
        e.setProduct(p); e.setWarehouse(w);
        e.setQuantityAvailable(new Quantity(avail));
        e.setQuantityReserved(new Quantity(res));
        e.setQuantityDamaged(new Quantity(dmg));
        return e;
    }

    @Test
    void handle_happyPath_updatesAndPublishes() {
        UUID productId = UUID.randomUUID();
        UUID warehouseId = UUID.randomUUID();
        int q = 3;

        var product = new ProductEntity(); product.setId(productId);
        var warehouse = new WarehouseEntity(); warehouse.setId(warehouseId);
        var inventory = inv(productId, warehouseId, 10, 0, 1);

        when(productRepo.findById(productId)).thenReturn(Optional.of(product));
        when(warehouseRepo.findById(warehouseId)).thenReturn(Optional.of(warehouse));
        when(inventoryRepo.findByProductIdAndWarehouseId(productId, warehouseId))
                .thenReturn(Optional.of(inventory));

        InventoryAdjustedEvent payload = mock(InventoryAdjustedEvent.class);
        @SuppressWarnings("unchecked")
        DomainEvent<InventoryAdjustedEvent> event = mock(DomainEvent.class);

        try (MockedStatic<InventoryMapping> map = mockStatic(InventoryMapping.class);
             MockedStatic<DomainEventFactory> def = mockStatic(DomainEventFactory.class)) {

            map.when(() -> InventoryMapping.toAdjustedEvent(inventory, product, warehouse, q, "Quebra"))
                    .thenReturn(payload);
            def.when(() -> DomainEventFactory.wrap(DomainEventType.INVENTORY_ADJUSTED, inventory.getId(), payload))
                    .thenReturn(event);

            UUID result = useCase.handle(new AdjustDamageCommand(productId, warehouseId, q, "Quebra"));

            assertEquals(inventory.getId(), result);
            assertEquals(7, inventory.getQuantityAvailable().getValue());
            assertEquals(4, inventory.getQuantityDamaged().getValue());

            verify(inventoryRepo).save(inventory);
            verify(publisher).publish(event);
        }
    }

    @Test
    void handle_invalidQuantity_throws() {
        assertThrows(CommandBusinessException.class,
                () -> useCase.handle(new AdjustDamageCommand(UUID.randomUUID(), UUID.randomUUID(), 0, "x")));
    }

    @Test
    void handle_insufficientAvailable_throws() {
        UUID productId = UUID.randomUUID();
        UUID warehouseId = UUID.randomUUID();

        when(productRepo.findById(productId)).thenReturn(Optional.of(new ProductEntity()));
        when(warehouseRepo.findById(warehouseId)).thenReturn(Optional.of(new WarehouseEntity()));
        when(inventoryRepo.findByProductIdAndWarehouseId(productId, warehouseId))
                .thenReturn(Optional.of(inv(productId, warehouseId, 2, 0, 0)));

        assertThrows(CommandBusinessException.class,
                () -> useCase.handle(new AdjustDamageCommand(productId, warehouseId, 3, "x")));
        verify(inventoryRepo, never()).save(any());
        verifyNoInteractions(publisher);
    }
}
