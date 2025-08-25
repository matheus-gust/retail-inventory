package com.mssys.retail.command.application.usecase.inventory;

import com.mssys.retail.command.application.CommandBusinessException;
import com.mssys.retail.command.application.command.inventory.SetThresholdsCommand;
import com.mssys.retail.command.application.mappings.InventoryMapping;
import com.mssys.retail.command.application.ports.in.inventory.SetThresholdsUseCase;
import com.mssys.retail.command.application.ports.in.messaging.DomainEventPublisher;
import com.mssys.retail.command.infra.persistence.entity.InventoryEntity;
import com.mssys.retail.command.infra.persistence.entity.ProductEntity;
import com.mssys.retail.command.infra.persistence.entity.Status;
import com.mssys.retail.command.infra.persistence.entity.WarehouseEntity;
import com.mssys.retail.command.infra.persistence.repository.InventoryJpaRepository;
import com.mssys.retail.command.infra.persistence.repository.ProductJpaRepository;
import com.mssys.retail.command.infra.persistence.repository.WarehouseJpaRepository;
import com.mssys.retail.command.infra.vo.Quantity;
import com.mssys.retail.shared.events.DomainEvent;
import com.mssys.retail.shared.events.DomainEventFactory;
import com.mssys.retail.shared.events.DomainEventType;
import com.mssys.retail.shared.events.InventoryThresholdsSetEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SetThresholdsUseCaseImpl implements SetThresholdsUseCase {

    private final InventoryJpaRepository inventoryRepo;
    private final ProductJpaRepository productRepo;
    private final WarehouseJpaRepository warehouseRepo;
    private final DomainEventPublisher publisher;

    @Override
    @Transactional
    public UUID handle(SetThresholdsCommand cmd) {
        if (cmd.minimumStockLevel() == null || cmd.minimumStockLevel() < 0)
            throw new CommandBusinessException("Mínimo não pode ser negativo");
        if (cmd.maximumStockLevel() == null || cmd.maximumStockLevel() <= 0 || cmd.maximumStockLevel() < cmd.minimumStockLevel())
            throw new CommandBusinessException("Máximo deve ser > 0 e >= mínimo");

        InventoryEntity inv = inventoryRepo.findByProductIdAndWarehouseId(cmd.productId(), cmd.warehouseId())
                .orElseGet(() -> {
                    ProductEntity product = productRepo.findById(cmd.productId())
                            .orElseThrow(() -> new CommandBusinessException("Produto não encontrado: " + cmd.productId()));
                    WarehouseEntity warehouse = warehouseRepo.findById(cmd.warehouseId())
                            .orElseThrow(() -> new CommandBusinessException("Warehouse não encontrado: " + cmd.warehouseId()));
                    InventoryEntity i = new InventoryEntity();
                    i.setId(UUID.randomUUID());
                    i.setProduct(product);
                    i.setWarehouse(warehouse);
                    i.setQuantityAvailable(new Quantity(0));
                    i.setQuantityReserved(new Quantity(0));
                    i.setQuantityDamaged(new Quantity(0));
                    i.setStatus(Status.ACTIVE);
                    return i;
                });

        inv.setMinimumStockLevel(new Quantity(cmd.minimumStockLevel()));
        inv.setMaximumStockLevel(new Quantity(cmd.maximumStockLevel()));

        inventoryRepo.save(inv);

        InventoryThresholdsSetEvent payload = InventoryMapping.toThresholdsSetEvent(inv, inv.getProduct(), inv.getWarehouse(), cmd.minimumStockLevel(), cmd.maximumStockLevel());
        DomainEvent<InventoryThresholdsSetEvent> event = DomainEventFactory.wrap(DomainEventType.INVENTORY_THRESHOLDS_SET, inv.getId(), payload);

        publisher.publish(event);

        return inv.getId();
    }
}
