package com.mssys.retail.command.application.usecase.inventory;

import com.mssys.retail.command.application.CommandBusinessException;
import com.mssys.retail.command.application.command.inventory.ReserveInventoryCommand;
import com.mssys.retail.command.application.mappings.InventoryMapping;
import com.mssys.retail.command.application.ports.in.inventory.ReserveInventoryUseCase;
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
import com.mssys.retail.shared.events.InventoryReservedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ReserveInventoryUseCaseImpl implements ReserveInventoryUseCase {

    private final InventoryJpaRepository inventoryRepo;
    private final ProductJpaRepository productRepo;
    private final WarehouseJpaRepository warehouseRepo;

    private final DomainEventPublisher publisher;

    @Override
    @Transactional
    public UUID handle(ReserveInventoryCommand cmd) {
        if (cmd.quantity() == null || cmd.quantity() <= 0)
            throw new CommandBusinessException("Quantidade inválida para reserva");

        InventoryEntity inv = inventoryRepo.findByProductIdAndWarehouseId(cmd.productId(), cmd.warehouseId())
                .orElseThrow(() -> new CommandBusinessException("Inventário não encontrado para reserva"));

        ProductEntity product = productRepo.findById(cmd.productId())
                .orElseThrow(() -> new CommandBusinessException("Produto não encontrado: " + cmd.productId()));

        WarehouseEntity warehouse = warehouseRepo.findById(cmd.warehouseId())
                .orElseThrow(() -> new CommandBusinessException("Warehouse não encontrado: " + cmd.warehouseId()));

        if (inv.getQuantityAvailable().isLower(new Quantity(cmd.quantity())))
            throw new CommandBusinessException("Estoque insuficiente para reserva");

        inv.setQuantityAvailable(inv.getQuantityAvailable().subtract(cmd.quantity()));
        inv.setQuantityReserved(inv.getQuantityReserved().add(cmd.quantity()));

        inventoryRepo.save(inv);

        InventoryReservedEvent payload = InventoryMapping.toReservedEvent(inv, product, warehouse, cmd.quantity());
        DomainEvent<InventoryReservedEvent> event = DomainEventFactory.wrap(DomainEventType.STOCK_RESERVED, inv.getId(), payload);

        publisher.publish(event);

        return inv.getId();
    }
}
