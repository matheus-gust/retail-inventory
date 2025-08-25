package com.mssys.retail.command.application.usecase.product;

import com.mssys.retail.command.application.CommandBusinessException;
import com.mssys.retail.command.application.command.product.CreateProductCommand;
import com.mssys.retail.command.application.mappings.ProductMapping;
import com.mssys.retail.command.application.ports.in.messaging.DomainEventPublisher;
import com.mssys.retail.command.infra.persistence.entity.ProductEntity;
import com.mssys.retail.command.infra.persistence.repository.ProductJpaRepository;
import com.mssys.retail.command.infra.vo.Sku;
import com.mssys.retail.shared.events.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CreateProductUseCaseImplTest {

    @Mock private ProductJpaRepository repository;
    @Mock private DomainEventPublisher publisher;
    @InjectMocks private CreateProductUseCaseImpl useCase;

    @Test
    void handle_whenSkuAlreadyExists_shouldThrowBusinessException() {
        CreateProductCommand cmd = new CreateProductCommand(
                "SKU-1", "Nome", "Desc", "Cat", BigDecimal.TEN, "Brand", "Model", "7890000000000"
        );

        when(repository.findBySku(new Sku("SKU-1"))).thenReturn(Optional.of(mock(ProductEntity.class)));

        assertThrows(CommandBusinessException.class, () -> useCase.handle(cmd));
        verify(repository, never()).save(any());
        verifyNoInteractions(publisher);
    }

    @Test
    void handle_shouldSaveAndPublish_andReturnId() {
        CreateProductCommand cmd = new CreateProductCommand(
                "SKU-1", "Nome", "Desc", "Cat", BigDecimal.TEN, "Brand", "Model", "7890000000000"
        );

        when(repository.findBySku(new Sku("SKU-1"))).thenReturn(Optional.empty());

        ProductCreatedEvent payload = mock(ProductCreatedEvent.class);
        @SuppressWarnings("unchecked")
        DomainEvent<ProductCreatedEvent> domainEvent = mock(DomainEvent.class);

        try (MockedStatic<ProductMapping> mapMock = mockStatic(ProductMapping.class);
             MockedStatic<DomainEventFactory> defMock = mockStatic(DomainEventFactory.class)) {

            mapMock.when(() -> ProductMapping.toCreatedEvent(any(ProductEntity.class))).thenReturn(payload);
            defMock.when(() -> DomainEventFactory.wrap(eq(DomainEventType.PRODUCT_CREATED), any(UUID.class), eq(payload)))
                    .thenReturn(domainEvent);

            ArgumentCaptor<ProductEntity> entityCaptor = ArgumentCaptor.forClass(ProductEntity.class);

            UUID result = useCase.handle(cmd);

            verify(repository).save(entityCaptor.capture());
            ProductEntity saved = entityCaptor.getValue();

            assertEquals(saved.getId(), result);
            assertEquals("SKU-1", saved.getSku().getValue());
            assertEquals("Nome", saved.getName());

            verify(publisher).publish(domainEvent);
        }
    }
}
