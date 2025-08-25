package com.mssys.retail.command.application.usecase.warehouse;

import com.mssys.retail.command.application.command.warehouse.CreateWarehouseCommand;
import com.mssys.retail.command.application.mappings.WarehouseMapping;
import com.mssys.retail.command.application.ports.in.messaging.DomainEventPublisher;
import com.mssys.retail.command.infra.persistence.entity.WarehouseEntity;
import com.mssys.retail.command.infra.persistence.repository.WarehouseJpaRepository;
import com.mssys.retail.shared.events.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CreateWarehouseUseCaseImplTest {

    @Mock private WarehouseJpaRepository repository;
    @Mock private DomainEventPublisher publisher;
    @InjectMocks private CreateWarehouseUseCaseImpl useCase;

    @Test
    void handle_shouldSaveAndPublishEvent_andReturnGeneratedId() {
        CreateWarehouseCommand cmd = new CreateWarehouseCommand(
                "Centro SP", "Rua A, 123", "São Paulo", "SP", "BR", "01000-000", "+55 11 99999-0000"
        );

        // Preparar mocks estáticos
        WarehouseCreatedEvent payload = mock(WarehouseCreatedEvent.class);
        @SuppressWarnings("unchecked")
        DomainEvent<WarehouseCreatedEvent> domainEvent = mock(DomainEvent.class);

        try (MockedStatic<WarehouseMapping> mapMock = mockStatic(WarehouseMapping.class);
             MockedStatic<DomainEventFactory> defMock = mockStatic(DomainEventFactory.class)) {

            mapMock.when(() -> WarehouseMapping.toCreatedEvent(any(WarehouseEntity.class)))
                    .thenReturn(payload);

            defMock.when(() -> DomainEventFactory.wrap(eq(DomainEventType.WAREHOUSE_CREATED), any(UUID.class), eq(payload)))
                    .thenReturn(domainEvent);

            ArgumentCaptor<WarehouseEntity> entityCaptor = ArgumentCaptor.forClass(WarehouseEntity.class);

            UUID returned = useCase.handle(cmd);

            // capturar o que foi salvo para comparar o id retornado
            verify(repository).save(entityCaptor.capture());
            WarehouseEntity saved = entityCaptor.getValue();

            assertEquals(saved.getId(), returned, "o UUID retornado deve ser o mesmo do entity salvo");

            verify(publisher).publish(domainEvent);
            verifyNoMoreInteractions(publisher, repository);
        }
    }
}
