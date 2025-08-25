package com.mssys.retail.command.application.usecase.warehouse;

import com.mssys.retail.command.application.command.warehouse.CreateWarehouseCommand;
import com.mssys.retail.command.application.mappings.WarehouseMapping;
import com.mssys.retail.command.application.ports.in.messaging.DomainEventPublisher;
import com.mssys.retail.command.application.ports.in.warehouse.CreateWarehouseUseCase;
import com.mssys.retail.command.infra.persistence.entity.WarehouseEntity;
import com.mssys.retail.command.infra.persistence.repository.WarehouseJpaRepository;
import com.mssys.retail.command.infra.vo.Address;
import com.mssys.retail.command.infra.vo.PhoneNumber;
import com.mssys.retail.shared.events.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CreateWarehouseUseCaseImpl  implements CreateWarehouseUseCase {

    private final WarehouseJpaRepository repository;
    private final DomainEventPublisher publisher;

    @Override
    @Transactional
    public UUID handle(CreateWarehouseCommand cmd) {
        Address address = Address.builder()
                .street(cmd.address())
                .city(cmd.city())
                .state(cmd.state())
                .country(cmd.country())
                .postalCode(cmd.postalCode())
                .build();

        WarehouseEntity wh = WarehouseEntity.builder()
                .id(UUID.randomUUID())
                .name(cmd.name())
                .address(address)
                .phone(new PhoneNumber(cmd.phone()))
                .build();

        WarehouseCreatedEvent payload = WarehouseMapping.toCreatedEvent(wh);
        DomainEvent<WarehouseCreatedEvent> event = DomainEventFactory.wrap(DomainEventType.WAREHOUSE_CREATED, wh.getId(), payload);

        repository.save(wh);
        publisher.publish(event);
        return wh.getId();
    }
}
