package com.mssys.retail.command.application.usecase.warehouse;

import com.mssys.retail.command.application.CommandBusinessException;
import com.mssys.retail.command.application.command.warehouse.DeleteWarehouseCommand;
import com.mssys.retail.command.application.mappings.WarehouseMapping;
import com.mssys.retail.command.application.ports.in.warehouse.DeleteWarehouseUseCase;
import com.mssys.retail.command.infra.persistence.entity.WarehouseEntity;
import com.mssys.retail.command.infra.persistence.repository.WarehouseJpaRepository;
import com.mssys.retail.command.messaging.DomainEventPublisherImpl;
import com.mssys.retail.shared.events.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DeleteWarehouseUseCaseImpl implements DeleteWarehouseUseCase {

    private final WarehouseJpaRepository repository;
    private final DomainEventPublisherImpl publisher;

    @Transactional
    public void handle(DeleteWarehouseCommand cmd) {
        WarehouseEntity wh = repository.findById(cmd.id())
                .orElseThrow(() -> new CommandBusinessException("Warehouse não encontrado: " + cmd.id()));
        repository.deleteById(wh.getId());

        WarehouseDeletedEvent payload = WarehouseMapping.toDeletedEvent(wh);
        DomainEvent<WarehouseDeletedEvent> event = DomainEventFactory.wrap(DomainEventType.WAREHOUSE_REMOVED, wh.getId(), payload);

        publisher.publish(event);
    }
}