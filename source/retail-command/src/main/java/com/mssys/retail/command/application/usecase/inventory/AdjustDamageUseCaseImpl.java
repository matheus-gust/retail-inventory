package com.mssys.retail.command.application.usecase.inventory;

import com.mssys.retail.command.application.CommandBusinessException;
import com.mssys.retail.command.application.command.inventory.AdjustDamageCommand;
import com.mssys.retail.command.application.mappings.InventoryMapping;
import com.mssys.retail.command.application.ports.in.inventory.AdjustDamageUseCase;
import com.mssys.retail.command.application.ports.in.messaging.DomainEventPublisher;
import com.mssys.retail.command.infra.persistence.entity.InventoryEntity;
import com.mssys.retail.command.infra.persistence.entity.ProductEntity;
import com.mssys.retail.command.infra.persistence.entity.WarehouseEntity;
import com.mssys.retail.command.infra.persistence.repository.InventoryJpaRepository;
import com.mssys.retail.command.infra.persistence.repository.ProductJpaRepository;
import com.mssys.retail.command.infra.persistence.repository.WarehouseJpaRepository;
import com.mssys.retail.command.infra.vo.Quantity;
import com.mssys.retail.shared.events.DomainEvent;
import com.mssys.retail.shared.events.DomainEventFactory;
import com.mssys.retail.shared.events.DomainEventType;
import com.mssys.retail.shared.events.InventoryAdjustedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AdjustDamageUseCaseImpl implements AdjustDamageUseCase {

    private final InventoryJpaRepository inventoryRepo;
    private final DomainEventPublisher publisher;
    private final ProductJpaRepository productRepo;
    private final WarehouseJpaRepository warehouseRepo;

    @Override
    @Transactional
    public UUID handle(AdjustDamageCommand cmd) {
        if (cmd.quantity() == null || cmd.quantity() <= 0)
            throw new CommandBusinessException("Quantidade inválida para avaria");

        ProductEntity product = productRepo.findById(cmd.productId())
                .orElseThrow(() -> new CommandBusinessException("Produto não encontrado: " + cmd.productId()));

        WarehouseEntity warehouse = warehouseRepo.findById(cmd.warehouseId())
                .orElseThrow(() -> new CommandBusinessException("Warehouse não encontrado: " + cmd.warehouseId()));

        InventoryEntity inv = inventoryRepo.findByProductIdAndWarehouseId(cmd.productId(), cmd.warehouseId())
                .orElseThrow(() -> new CommandBusinessException("Inventário não encontrado para ajuste de avaria"));

        if (inv.getQuantityAvailable().isLower(new Quantity(cmd.quantity())))
            throw new CommandBusinessException("Estoque disponível insuficiente para marcar como avaria");

        inv.setQuantityAvailable(inv.getQuantityAvailable().subtract(cmd.quantity()));
        inv.setQuantityDamaged(inv.getQuantityDamaged().add(cmd.quantity()));

        inventoryRepo.save(inv);

        InventoryAdjustedEvent payload = InventoryMapping.toAdjustedEvent(inv, product, warehouse, cmd.quantity(), cmd.reason());
        DomainEvent<InventoryAdjustedEvent> event = DomainEventFactory.wrap(DomainEventType.INVENTORY_ADJUSTED, inv.getId(), payload);

        publisher.publish(event);

        return inv.getId();
    }
}
