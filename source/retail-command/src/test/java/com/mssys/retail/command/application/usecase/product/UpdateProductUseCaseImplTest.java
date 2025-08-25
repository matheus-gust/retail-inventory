package com.mssys.retail.command.application.usecase.product;

import com.mssys.retail.command.application.CommandBusinessException;
import com.mssys.retail.command.application.command.product.UpdateProductCommand;
import com.mssys.retail.command.application.mappings.ProductMapping;
import com.mssys.retail.command.application.ports.in.messaging.DomainEventPublisher;
import com.mssys.retail.command.infra.persistence.entity.ProductEntity;
import com.mssys.retail.command.infra.persistence.repository.ProductJpaRepository;
import com.mssys.retail.shared.events.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UpdateProductUseCaseImplTest {

    @Mock private ProductJpaRepository repository;
    @Mock private DomainEventPublisher publisher;
    @InjectMocks private UpdateProductUseCaseImpl useCase;

    @Test
    void handle_shouldUpdate_SaveAndPublish() {
        UUID id = UUID.randomUUID();
        ProductEntity existing = ProductEntity.builder().id(id).name("Old").build();
        when(repository.findById(id)).thenReturn(Optional.of(existing));
        var proce = new BigDecimal("25.00");
        UpdateProductCommand cmd = new UpdateProductCommand(
                UUID.randomUUID(), "SKU-1", "Novo", "Desc", "Cat",
                proce, "Brand", "Model", "7890000000000"
        );

        ProductUpdatedEvent payload = mock(ProductUpdatedEvent.class);
        @SuppressWarnings("unchecked")
        DomainEvent<ProductUpdatedEvent> domainEvent = mock(DomainEvent.class);

        try (MockedStatic<ProductMapping> mapMock = mockStatic(ProductMapping.class);
             MockedStatic<DomainEventFactory> defMock = mockStatic(DomainEventFactory.class)) {

            mapMock.when(() -> ProductMapping.toUpdatedEvent(any(ProductEntity.class)))
                    .thenReturn(payload);
            defMock.when(() -> DomainEventFactory.wrap(DomainEventType.PRODUCT_UPDATED, id, payload))
                    .thenReturn(domainEvent);

            useCase.handle(id, cmd);

            verify(repository).findById(id);

            ArgumentCaptor<ProductEntity> entityCaptor = ArgumentCaptor.forClass(ProductEntity.class);
            verify(repository).save(entityCaptor.capture());
            ProductEntity saved = entityCaptor.getValue();
            assertEquals(id, saved.getId());
            assertEquals("Novo", saved.getName());
            assertEquals("SKU-1", saved.getSku().getValue());
            assertEquals(proce, saved.getPrice().getAmount());

            verify(repository).findById(id);
            verify(repository).save(any(ProductEntity.class));

            verify(publisher).publish(domainEvent);
            verifyNoMoreInteractions(publisher);
        }
    }


    @Test
    void handle_whenNotFound_shouldThrowBusinessException() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());

        UpdateProductCommand cmd = new UpdateProductCommand(
                UUID.randomUUID(), "SKU", "Nome", "Desc", "Cat", BigDecimal.ONE, "Brand", "Model", "EAN"
        );

        assertThrows(CommandBusinessException.class, () -> useCase.handle(id, cmd));
        verify(repository, never()).save(any());
    }
}
