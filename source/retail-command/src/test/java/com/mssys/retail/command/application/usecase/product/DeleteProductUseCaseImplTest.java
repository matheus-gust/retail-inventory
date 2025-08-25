package com.mssys.retail.command.application.usecase.product;

import com.mssys.retail.command.application.CommandBusinessException;
import com.mssys.retail.command.application.command.product.DeleteProductCommand;
import com.mssys.retail.command.application.mappings.ProductMapping;
import com.mssys.retail.command.application.ports.in.messaging.DomainEventPublisher;
import com.mssys.retail.command.infra.persistence.entity.ProductEntity;
import com.mssys.retail.command.infra.persistence.repository.ProductJpaRepository;
import com.mssys.retail.shared.events.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DeleteProductUseCaseImplTest {

    @Mock private ProductJpaRepository repository;
    @Mock private DomainEventPublisher publisher;
    @InjectMocks private DeleteProductUseCaseImpl useCase;

    @Test
    void handle_shouldDeleteAndPublish() {
        UUID id = UUID.randomUUID();
        ProductEntity existing = ProductEntity.builder().id(id).name("P1").build();

        when(repository.findById(id)).thenReturn(Optional.of(existing));

        DeleteProductCommand cmd = new DeleteProductCommand(id);

        ProductDeletedEvent payload = mock(ProductDeletedEvent.class);
        @SuppressWarnings("unchecked")
        DomainEvent<ProductDeletedEvent> domainEvent = mock(DomainEvent.class);

        try (MockedStatic<ProductMapping> mapMock = mockStatic(ProductMapping.class);
             MockedStatic<DomainEventFactory> defMock = mockStatic(DomainEventFactory.class)) {

            mapMock.when(() -> ProductMapping.toDeletedEvent(existing)).thenReturn(payload);
            defMock.when(() -> DomainEventFactory.wrap(DomainEventType.PRODUCT_REMOVED, id, payload))
                    .thenReturn(domainEvent);

            useCase.handle(cmd);

            verify(repository).delete(existing);
            verify(publisher).publish(domainEvent);
            verifyNoMoreInteractions(repository, publisher);
        }
    }

    @Test
    void handle_whenNotFound_shouldThrowBusinessException() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());

        DeleteProductCommand cmd = new DeleteProductCommand(id);

        assertThrows(CommandBusinessException.class, () -> useCase.handle(cmd));
        verify(repository, never()).delete(any());
    }
}
