package com.mssys.retail.command.application.usecase.warehouse;

import com.mssys.retail.command.application.CommandBusinessException;
import com.mssys.retail.command.application.command.warehouse.DeleteWarehouseCommand;
import com.mssys.retail.command.application.mappings.WarehouseMapping;
import com.mssys.retail.command.infra.persistence.entity.WarehouseEntity;
import com.mssys.retail.command.infra.persistence.repository.WarehouseJpaRepository;
import com.mssys.retail.command.messaging.DomainEventPublisherImpl;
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
class DeleteWarehouseUseCaseImplTest {

    @Mock private WarehouseJpaRepository repository;
    @Mock private DomainEventPublisherImpl publisher;
    @InjectMocks private DeleteWarehouseUseCaseImpl useCase;

    @Test
    void handle_shouldDeleteAndPublish() {
        UUID id = UUID.randomUUID();
        WarehouseEntity existing = WarehouseEntity.builder().id(id).name("W1").build();

        when(repository.findById(id)).thenReturn(Optional.of(existing));

        DeleteWarehouseCommand cmd = new DeleteWarehouseCommand(id);

        WarehouseDeletedEvent payload = mock(WarehouseDeletedEvent.class);
        @SuppressWarnings("unchecked")
        DomainEvent<WarehouseDeletedEvent> domainEvent = mock(DomainEvent.class);

        try (MockedStatic<WarehouseMapping> mapMock = mockStatic(WarehouseMapping.class);
             MockedStatic<DomainEventFactory> defMock = mockStatic(DomainEventFactory.class)) {

            mapMock.when(() -> WarehouseMapping.toDeletedEvent(existing)).thenReturn(payload);
            defMock.when(() -> DomainEventFactory.wrap(DomainEventType.WAREHOUSE_REMOVED, id, payload))
                    .thenReturn(domainEvent);

            useCase.handle(cmd);

            verify(repository).deleteById(id);
            verify(publisher).publish(domainEvent);
            verifyNoMoreInteractions(repository, publisher);
        }
    }

    @Test
    void handle_whenNotFound_shouldThrowBusinessException() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());

        DeleteWarehouseCommand cmd = new DeleteWarehouseCommand(id);

        assertThrows(CommandBusinessException.class, () -> useCase.handle(cmd));
        verify(repository, never()).deleteById(any());
    }
}
