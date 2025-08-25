package com.mssys.retail.command.application.usecase.product;

import com.mssys.retail.command.application.CommandBusinessException;
import com.mssys.retail.command.application.command.product.UpdateProductCommand;
import com.mssys.retail.command.application.mappings.ProductMapping;
import com.mssys.retail.command.application.ports.in.messaging.DomainEventPublisher;
import com.mssys.retail.command.application.ports.in.product.UpdateProductUseCase;
import com.mssys.retail.command.infra.persistence.entity.ProductEntity;
import com.mssys.retail.command.infra.persistence.repository.ProductJpaRepository;
import com.mssys.retail.command.infra.vo.Ean;
import com.mssys.retail.command.infra.vo.Price;
import com.mssys.retail.command.infra.vo.Sku;
import com.mssys.retail.shared.events.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UpdateProductUseCaseImpl implements UpdateProductUseCase {

    private final ProductJpaRepository repository;
    private final DomainEventPublisher publisher;

    @Transactional
    public void handle(UUID id, UpdateProductCommand cmd) {

        ProductEntity product = repository.findById(id)
                .orElseThrow(() -> new CommandBusinessException("Produto não encontrado: " + id));

        Optional<ProductEntity> prdSku = repository.findBySku(new Sku(cmd.sku()));
        if(prdSku.isPresent() && !product.getId().equals(prdSku.get().getId())) {
            throw new CommandBusinessException("SKU já existente: " + cmd.sku());
        }

        product.setSku(new Sku(cmd.sku()));
        product.setName(cmd.name());
        product.setDescription(cmd.description());
        product.setCategory(cmd.category());
        product.setPrice(new Price(cmd.price()));
        product.setBrand(cmd.brand());
        product.setModel(cmd.model());
        product.setEan(new Ean(cmd.ean()));

        repository.save(product);

        ProductUpdatedEvent payload = ProductMapping.toUpdatedEvent(product);
        DomainEvent<ProductUpdatedEvent> event = DomainEventFactory.wrap(DomainEventType.PRODUCT_UPDATED, product.getId(), payload);

        publisher.publish(event);
    }
}
