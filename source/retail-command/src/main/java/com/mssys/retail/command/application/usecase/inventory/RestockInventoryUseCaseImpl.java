package com.mssys.retail.command.application.usecase.inventory;

import com.mssys.retail.command.application.CommandBusinessException;
import com.mssys.retail.command.application.command.inventory.RestockInventoryCommand;
import com.mssys.retail.command.application.mappings.InventoryMapping;
import com.mssys.retail.command.application.ports.in.inventory.RestockInventoryUseCase;
import com.mssys.retail.command.application.ports.in.messaging.DomainEventPublisher;
import com.mssys.retail.command.infra.persistence.entity.InventoryEntity;
import com.mssys.retail.command.infra.persistence.entity.ProductEntity;
import com.mssys.retail.command.infra.persistence.entity.Status;
import com.mssys.retail.command.infra.persistence.entity.WarehouseEntity;
import com.mssys.retail.command.infra.persistence.repository.InventoryJpaRepository;
import com.mssys.retail.command.infra.persistence.repository.ProductJpaRepository;
import com.mssys.retail.command.infra.persistence.repository.WarehouseJpaRepository;
import com.mssys.retail.command.infra.vo.BatchNumber;
import com.mssys.retail.command.infra.vo.Location;
import com.mssys.retail.command.infra.vo.Quantity;
import com.mssys.retail.shared.events.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RestockInventoryUseCaseImpl implements RestockInventoryUseCase {

    private final InventoryJpaRepository inventoryRepo;
    private final ProductJpaRepository productRepo;
    private final WarehouseJpaRepository warehouseRepo;
    private final DomainEventPublisher publisher;

    @Override
    @Transactional
    public UUID handle(RestockInventoryCommand cmd) {
        if (cmd.quantity() == null || cmd.quantity() <= 0) {
            throw new CommandBusinessException("Quantidade inválida para reposição");
        }

        ProductEntity product = productRepo.findById(cmd.productId())
                .orElseThrow(() -> new CommandBusinessException("Produto não encontrado: " + cmd.productId()));

        WarehouseEntity warehouse = warehouseRepo.findById(cmd.warehouseId())
                .orElseThrow(() -> new CommandBusinessException("Warehouse não encontrado: " + cmd.warehouseId()));

        InventoryEntity inv = inventoryRepo.findByProductIdAndWarehouseId(cmd.productId(), cmd.warehouseId())
                .orElseGet(() -> {
                    InventoryEntity i = new InventoryEntity();
                    i.setId(UUID.randomUUID());
                    i.setProduct(product);
                    i.setWarehouse(warehouse);
                    i.setQuantityAvailable(new Quantity(0));
                    i.setQuantityReserved(new Quantity(0));
                    i.setQuantityDamaged(new Quantity(0));
                    i.setMinimumStockLevel(new Quantity(0));
                    i.setMaximumStockLevel(new Quantity(1000));
                    i.setStatus(Status.ACTIVE);
                    return i;
                });

        inv.setQuantityAvailable(inv.getQuantityAvailable().add(cmd.quantity()));
        inv.setLastRestockDate(LocalDateTime.now());
        if (cmd.location() != null) inv.setLocation(new Location(cmd.location()));
        if (cmd.batchNumber() != null) inv.setBatchNumber(new BatchNumber(cmd.batchNumber()));
        if (cmd.expirationDate() != null) inv.setExpirationDate(cmd.expirationDate());

        inventoryRepo.save(inv);

        InventoryRestockedEvent payload = InventoryMapping.toRestockedEvent(inv, product, warehouse, cmd.quantity());
        DomainEvent<InventoryRestockedEvent> event = DomainEventFactory.wrap(DomainEventType.STOCK_REPLENISHED, inv.getId(), payload);

        publisher.publish(event);

        return inv.getId();
    }
}
