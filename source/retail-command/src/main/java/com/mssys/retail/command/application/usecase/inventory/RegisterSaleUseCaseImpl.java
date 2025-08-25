package com.mssys.retail.command.application.usecase.inventory;

import com.mssys.retail.command.application.CommandBusinessException;
import com.mssys.retail.command.application.command.inventory.RegisterSaleCommand;
import com.mssys.retail.command.application.mappings.InventoryMapping;
import com.mssys.retail.command.application.ports.in.inventory.RegisterSaleUseCase;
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
import com.mssys.retail.shared.events.InventorySaleRegisteredEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RegisterSaleUseCaseImpl implements RegisterSaleUseCase {

    private final InventoryJpaRepository inventoryRepo;
    private final DomainEventPublisher publisher;
    private final WarehouseJpaRepository warehouseRepo;
    private final ProductJpaRepository productRepo;

    @Override
    @Transactional
    public UUID handle(RegisterSaleCommand cmd) {
        if (cmd.quantity() == null || cmd.quantity() <= 0)
            throw new CommandBusinessException("Quantidade inválida para venda");

        ProductEntity product = productRepo.findById(cmd.productId())
                .orElseThrow(() -> new CommandBusinessException("Produto não encontrado: " + cmd.productId()));

        WarehouseEntity warehouse = warehouseRepo.findById(cmd.warehouseId())
                .orElseThrow(() -> new CommandBusinessException("Warehouse não encontrado: " + cmd.warehouseId()));

        InventoryEntity inv = inventoryRepo.findByProductIdAndWarehouseId(cmd.productId(), cmd.warehouseId())
                .orElseThrow(() -> new CommandBusinessException("Inventário não encontrado para venda"));

        Integer remaining = cmd.quantity();
        Integer consumeFromReserved = Math.min(inv.getQuantityReserved().getValue(), remaining);
        inv.setQuantityReserved(inv.getQuantityReserved().subtract(consumeFromReserved));
        remaining -= consumeFromReserved;

        if (inv.getQuantityAvailable().isLower(new Quantity(remaining)))
            throw new CommandBusinessException("Estoque insuficiente para registrar venda");

        inv.setQuantityAvailable(inv.getQuantityAvailable().subtract(remaining));
        inv.setLastSaleDate(LocalDateTime.now());

        inventoryRepo.save(inv);

        InventorySaleRegisteredEvent payload = InventoryMapping.toSaleRegisteredEvent(inv, product, warehouse, cmd.quantity());
        DomainEvent<InventorySaleRegisteredEvent> event = DomainEventFactory.wrap(DomainEventType.INVENTORY_SALE_REGISTERED, inv.getId(), payload);

        publisher.publish(event);

        return inv.getId();
    }
}
