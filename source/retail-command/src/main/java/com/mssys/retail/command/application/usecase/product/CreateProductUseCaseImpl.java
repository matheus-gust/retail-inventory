package com.mssys.retail.command.application.usecase.product;

import com.mssys.retail.command.application.CommandBusinessException;
import com.mssys.retail.command.application.command.product.CreateProductCommand;
import com.mssys.retail.command.application.mappings.ProductMapping;
import com.mssys.retail.command.application.ports.in.messaging.DomainEventPublisher;
import com.mssys.retail.command.application.ports.in.product.CreateProductUseCase;
import com.mssys.retail.command.infra.persistence.entity.ProductEntity;
import com.mssys.retail.command.infra.persistence.repository.ProductJpaRepository;
import com.mssys.retail.command.infra.vo.Ean;
import com.mssys.retail.command.infra.vo.Price;
import com.mssys.retail.command.infra.vo.Sku;
import com.mssys.retail.shared.events.DomainEvent;
import com.mssys.retail.shared.events.DomainEventFactory;
import com.mssys.retail.shared.events.DomainEventType;
import com.mssys.retail.shared.events.ProductCreatedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CreateProductUseCaseImpl implements CreateProductUseCase {

    private final ProductJpaRepository repository;
    private final DomainEventPublisher publisher;

    @Override
    @Transactional
    public UUID handle(CreateProductCommand cmd) {

        repository.findBySku(new Sku(cmd.sku())).ifPresent(p -> {
            throw new CommandBusinessException("SKU já existente: " + cmd.sku());
        });


        ProductEntity product = ProductEntity.builder()
                .id(UUID.randomUUID())
                .sku(new Sku(cmd.sku()))
                .name(cmd.name())
                .description(cmd.description())
                .category(cmd.category())
                .price(new Price(cmd.price()))
                .brand(cmd.brand())
                .model(cmd.model())
                .ean(new Ean(cmd.ean()))
                .build();

        repository.save(product);

        ProductCreatedEvent payload = ProductMapping.toCreatedEvent(product);
        DomainEvent<ProductCreatedEvent> event = DomainEventFactory.wrap(DomainEventType.PRODUCT_CREATED, product.getId(), payload);

        publisher.publish(event);
        return product.getId();
    }
}
