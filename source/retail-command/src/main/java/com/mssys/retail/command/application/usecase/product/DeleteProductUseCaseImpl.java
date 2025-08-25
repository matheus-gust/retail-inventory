package com.mssys.retail.command.application.usecase.product;


import com.mssys.retail.command.application.CommandBusinessException;
import com.mssys.retail.command.application.command.product.DeleteProductCommand;
import com.mssys.retail.command.application.mappings.ProductMapping;
import com.mssys.retail.command.application.ports.in.messaging.DomainEventPublisher;
import com.mssys.retail.command.application.ports.in.product.DeleteProductUseCase;
import com.mssys.retail.command.infra.persistence.entity.ProductEntity;
import com.mssys.retail.command.infra.persistence.repository.ProductJpaRepository;
import com.mssys.retail.shared.events.DomainEvent;
import com.mssys.retail.shared.events.DomainEventFactory;
import com.mssys.retail.shared.events.DomainEventType;
import com.mssys.retail.shared.events.ProductDeletedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DeleteProductUseCaseImpl implements DeleteProductUseCase {

    private final ProductJpaRepository repository;
    private final DomainEventPublisher publisher;

    @Override
    @Transactional
    public void handle(DeleteProductCommand cmd) {
        ProductEntity product = repository.findById(cmd.id())
                .orElseThrow(() -> new CommandBusinessException("Produto não encontrado: " + cmd.id()));
        repository.delete(product);

        ProductDeletedEvent payload = ProductMapping.toDeletedEvent(product);
        DomainEvent<ProductDeletedEvent> event = DomainEventFactory.wrap(DomainEventType.PRODUCT_REMOVED, product.getId(), payload);

        publisher.publish(event);
    }
}
