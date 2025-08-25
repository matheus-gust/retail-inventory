package com.mssys.retail.command.application.usecase.inventory;

import com.mssys.retail.command.application.CommandBusinessException;
import com.mssys.retail.command.application.command.inventory.RegisterSaleCommand;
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
class RegisterSaleUseCaseImplTest {

    @Mock private InventoryJpaRepository inventoryRepo;
    @Mock private ProductJpaRepository productRepo;
    @Mock private WarehouseJpaRepository warehouseRepo;
    @Mock private DomainEventPublisher publisher;

    @InjectMocks private RegisterSaleUseCaseImpl useCase;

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
    void handle_consumesReservedFirst_thenAvailable_andPublishes() {
        UUID productId = UUID.randomUUID();
        UUID warehouseId = UUID.randomUUID();
        int saleQty = 7;

        ProductEntity product = new ProductEntity(); product.setId(productId);
        WarehouseEntity warehouse = new WarehouseEntity(); warehouse.setId(warehouseId);
        InventoryEntity inventory = inv(productId, warehouseId, 5, 4); // 4 reservados + 3 disponíveis

        when(productRepo.findById(productId)).thenReturn(Optional.of(product));
        when(warehouseRepo.findById(warehouseId)).thenReturn(Optional.of(warehouse));
        when(inventoryRepo.findByProductIdAndWarehouseId(productId, warehouseId))
                .thenReturn(Optional.of(inventory));

        InventorySaleRegisteredEvent payload = mock(InventorySaleRegisteredEvent.class);
        @SuppressWarnings("unchecked")
        DomainEvent<InventorySaleRegisteredEvent> event = mock(DomainEvent.class);

        try (MockedStatic<InventoryMapping> map = mockStatic(InventoryMapping.class);
             MockedStatic<DomainEventFactory> def = mockStatic(DomainEventFactory.class)) {

            map.when(() -> InventoryMapping.toSaleRegisteredEvent(inventory, product, warehouse, saleQty))
                    .thenReturn(payload);
            def.when(() -> DomainEventFactory.wrap(DomainEventType.INVENTORY_SALE_REGISTERED, inventory.getId(), payload))
                    .thenReturn(event);

            UUID result = useCase.handle(new RegisterSaleCommand(productId, warehouseId, saleQty));

            assertEquals(inventory.getId(), result);
            assertEquals(0, inventory.getQuantityReserved().getValue()); // 4 -> 0
            assertEquals(2, inventory.getQuantityAvailable().getValue()); // 5 -> 2 (consumiu 3)
            verify(inventoryRepo).save(inventory);
            verify(publisher).publish(event);
        }
    }

    @Test
    void handle_insufficientStock_throws() {
        UUID productId = UUID.randomUUID();
        UUID warehouseId = UUID.randomUUID();

        when(productRepo.findById(productId)).thenReturn(Optional.of(new ProductEntity()));
        when(warehouseRepo.findById(warehouseId)).thenReturn(Optional.of(new WarehouseEntity()));
        when(inventoryRepo.findByProductIdAndWarehouseId(productId, warehouseId))
                .thenReturn(Optional.of(inv(productId, warehouseId, 1, 1))); // total=2

        assertThrows(CommandBusinessException.class,
                () -> useCase.handle(new RegisterSaleCommand(productId, warehouseId, 3)));
        verify(inventoryRepo, never()).save(any());
    }

    @Test
    void handle_invalidQuantity_throws() {
        assertThrows(CommandBusinessException.class,
                () -> useCase.handle(new RegisterSaleCommand(UUID.randomUUID(), UUID.randomUUID(), 0)));
    }
}
