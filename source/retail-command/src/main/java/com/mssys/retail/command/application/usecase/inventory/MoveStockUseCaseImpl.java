package com.mssys.retail.command.application.usecase.inventory;

import com.mssys.retail.command.application.CommandBusinessException;
import com.mssys.retail.command.application.command.inventory.MoveStockCommand;
import com.mssys.retail.command.application.mappings.InventoryMapping;
import com.mssys.retail.command.application.ports.in.inventory.MoveStockUseCase;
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
public class MoveStockUseCaseImpl implements MoveStockUseCase {

    private final InventoryJpaRepository inventoryRepo;
    private final ProductJpaRepository productRepo;
    private final WarehouseJpaRepository warehouseRepo;
    private final DomainEventPublisher publisher;

    @Override
    @Transactional
    public UUID handle(MoveStockCommand cmd) {
        if (cmd.quantity() == null || cmd.quantity() <= 0)
            throw new CommandBusinessException("Quantidade inválida para transferência");
        if (cmd.fromWarehouseId().equals(cmd.toWarehouseId()))
            throw new CommandBusinessException("Origem e destino não podem ser iguais");

        InventoryEntity from = inventoryRepo.findByProductIdAndWarehouseId(cmd.productId(), cmd.fromWarehouseId())
                .orElseThrow(() -> new CommandBusinessException("Inventário de origem não encontrado"));

        if (from.getQuantityAvailable().isLower(new Quantity(cmd.quantity())))
            throw new CommandBusinessException("Estoque disponível insuficiente na origem");

        from.setQuantityAvailable(from.getQuantityAvailable().subtract(cmd.quantity()));
        inventoryRepo.save(from);

        InventoryEntity to = inventoryRepo.findByProductIdAndWarehouseId(cmd.productId(), cmd.toWarehouseId())
                .orElseGet(() -> {
                    ProductEntity product = productRepo.findById(cmd.productId())
                            .orElseThrow(() -> new CommandBusinessException("Produto não encontrado: " + cmd.productId()));
                    WarehouseEntity wh = warehouseRepo.findById(cmd.toWarehouseId())
                            .orElseThrow(() -> new CommandBusinessException("Warehouse destino não encontrado: " + cmd.toWarehouseId()));
                    InventoryEntity i = new InventoryEntity();
                    i.setId(UUID.randomUUID());
                    i.setProduct(product);
                    i.setWarehouse(wh);
                    i.setQuantityAvailable(new Quantity(0));
                    i.setQuantityReserved(new Quantity(0));
                    i.setQuantityDamaged(new Quantity(0));
                    i.setMinimumStockLevel(new Quantity(0));
                    i.setMaximumStockLevel(new Quantity(Integer.MAX_VALUE));
                    i.setStatus(Status.ACTIVE);
                    return i;
                });

        to.setQuantityAvailable(to.getQuantityAvailable().add(cmd.quantity()));
        to.setLastRestockDate(LocalDateTime.now());
        if (cmd.location() != null) to.setLocation(new Location(cmd.location()));
        if (cmd.batchNumber() != null) to.setBatchNumber(new BatchNumber(cmd.batchNumber()));
        if (cmd.expirationDate() != null) to.setExpirationDate(cmd.expirationDate());

        inventoryRepo.save(to);

        InventoryMovedEvent payload = InventoryMapping.toMovedEvent(to.getProduct(), from.getWarehouse(), to.getWarehouse(), cmd.quantity());
        DomainEvent<InventoryMovedEvent> event = DomainEventFactory.wrap(DomainEventType.INVENTORY_MOVED, to.getId(), payload);

        publisher.publish(event);

        return to.getId();
    }
}
