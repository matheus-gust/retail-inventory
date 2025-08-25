package com.mssys.retail.command.application.usecase.inventory;

import com.mssys.retail.command.application.CommandBusinessException;
import com.mssys.retail.command.application.command.inventory.CancelReservationCommand;
import com.mssys.retail.command.application.mappings.InventoryMapping;
import com.mssys.retail.command.application.ports.in.inventory.CancelReservationUseCase;
import com.mssys.retail.command.application.ports.in.messaging.DomainEventPublisher;
import com.mssys.retail.command.infra.persistence.entity.InventoryEntity;
import com.mssys.retail.command.infra.persistence.entity.ProductEntity;
import com.mssys.retail.command.infra.persistence.entity.WarehouseEntity;
import com.mssys.retail.command.infra.persistence.repository.InventoryJpaRepository;
import com.mssys.retail.command.infra.persistence.repository.ProductJpaRepository;
import com.mssys.retail.command.infra.persistence.repository.WarehouseJpaRepository;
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
public class CancelReservationUseCaseImpl implements CancelReservationUseCase {

    private final InventoryJpaRepository inventoryRepo;
    private final DomainEventPublisher publisher;
    private final ProductJpaRepository productRepo;
    private final WarehouseJpaRepository warehouseRepo;

    @Override
    @Transactional
    public UUID handle(CancelReservationCommand cmd) {
        if (cmd.quantity() == null || cmd.quantity() <= 0)
            throw new CommandBusinessException("Quantidade inválida para cancelamento");

        ProductEntity product = productRepo.findById(cmd.productId())
                .orElseThrow(() -> new CommandBusinessException("Produto não encontrado: " + cmd.productId()));

        WarehouseEntity warehouse = warehouseRepo.findById(cmd.warehouseId())
                .orElseThrow(() -> new CommandBusinessException("Warehouse não encontrado: " + cmd.warehouseId()));

        InventoryEntity inv = inventoryRepo.findByProductIdAndWarehouseId(cmd.productId(), cmd.warehouseId())
                .orElseThrow(() -> new CommandBusinessException("Inventário não encontrado para cancelamento"));

        if (inv.getQuantityReserved().isLower(new Quantity(cmd.quantity())))
            throw new CommandBusinessException("Quantidade reservada insuficiente para cancelar");

        inv.setQuantityReserved(inv.getQuantityReserved().subtract(cmd.quantity()));
        inv.setQuantityAvailable(inv.getQuantityAvailable().add(cmd.quantity()));

        inventoryRepo.save(inv);

        InventoryReservationCanceledEvent payload = InventoryMapping.toReservationCanceledEvent(inv, product, warehouse, cmd.quantity());
        DomainEvent<InventoryMovedEvent> event = DomainEventFactory.wrap(DomainEventType.STOCK_RELEASED, inv.getId(), payload);

        publisher.publish(event);

        return inv.getId();
    }
}
