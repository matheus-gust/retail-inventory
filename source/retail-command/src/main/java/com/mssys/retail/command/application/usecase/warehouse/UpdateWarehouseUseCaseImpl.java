package com.mssys.retail.command.application.usecase.warehouse;

import com.mssys.retail.command.application.CommandBusinessException;
import com.mssys.retail.command.application.command.warehouse.UpdateWarehouseCommand;
import com.mssys.retail.command.application.mappings.WarehouseMapping;
import com.mssys.retail.command.application.ports.in.messaging.DomainEventPublisher;
import com.mssys.retail.command.application.ports.in.warehouse.UpdateWarehouseUseCase;
import com.mssys.retail.command.infra.persistence.entity.WarehouseEntity;
import com.mssys.retail.command.infra.persistence.repository.WarehouseJpaRepository;
import com.mssys.retail.command.infra.vo.Address;
import com.mssys.retail.command.infra.vo.PhoneNumber;
import com.mssys.retail.shared.events.DomainEvent;
import com.mssys.retail.shared.events.DomainEventFactory;
import com.mssys.retail.shared.events.DomainEventType;
import com.mssys.retail.shared.events.WarehouseUpdatedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;


@Service
@RequiredArgsConstructor
public class UpdateWarehouseUseCaseImpl implements UpdateWarehouseUseCase {

    private final WarehouseJpaRepository repository;
    private final DomainEventPublisher publisher;

    @Override
    @Transactional
    public void handle(UUID id, UpdateWarehouseCommand cmd) {
        Address address = Address.builder()
                .street(cmd.address())
                .city(cmd.city())
                .state(cmd.state())
                .country(cmd.country())
                .postalCode(cmd.postalCode())
                .build();

        WarehouseEntity wh = repository.findById(id)
                .orElseThrow(() -> new CommandBusinessException("Warehouse não encontrado: " + id));
        wh.setName(cmd.name());
        wh.setAddress(address);
        wh.setPhone(new PhoneNumber(cmd.phone()));
        repository.save(wh);

        WarehouseUpdatedEvent payload = WarehouseMapping.toUpdatedEvent(wh);
        DomainEvent<WarehouseUpdatedEvent> event = DomainEventFactory.wrap(DomainEventType.WAREHOUSE_UPDATED, wh.getId(), payload);
        publisher.publish(event);
    }
}
