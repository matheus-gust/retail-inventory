package com.mssys.retail.command.application.usecase.warehouse;

import com.mssys.retail.command.application.CommandBusinessException;
import com.mssys.retail.command.application.command.warehouse.UpdateWarehouseCommand;
import com.mssys.retail.command.application.mappings.WarehouseMapping;
import com.mssys.retail.command.application.ports.in.messaging.DomainEventPublisher;
import com.mssys.retail.command.infra.persistence.entity.WarehouseEntity;
import com.mssys.retail.command.infra.persistence.repository.WarehouseJpaRepository;
import com.mssys.retail.command.infra.vo.Address;
import com.mssys.retail.command.infra.vo.PhoneNumber;
import com.mssys.retail.shared.events.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UpdateWarehouseUseCaseImplTest {

    @Mock private WarehouseJpaRepository repository;
    @Mock private DomainEventPublisher publisher;
    @InjectMocks private UpdateWarehouseUseCaseImpl useCase;

    @Test
    void handle_shouldUpdateEntity_SaveAndPublish() {
        UUID id = UUID.randomUUID();
        WarehouseEntity existing = WarehouseEntity.builder()
                .id(id)
                .name("Antigo")
                .address(Address.builder().street("X").city("Y").state("Z").country("BR").postalCode("000").build())
                .phone(new PhoneNumber("+00 0 0000-0000"))
                .build();

        when(repository.findById(id)).thenReturn(Optional.of(existing));

        UpdateWarehouseCommand cmd = new UpdateWarehouseCommand(
                UUID.randomUUID(),"Novo Nome", "Rua B, 456", "São Paulo", "SP", "BR", "02000-000", "+55 11 98888-7777"
        );

        WarehouseUpdatedEvent payload = mock(WarehouseUpdatedEvent.class);
        @SuppressWarnings("unchecked")
        DomainEvent<WarehouseUpdatedEvent> domainEvent = mock(DomainEvent.class);

        try (MockedStatic<WarehouseMapping> mapMock = mockStatic(WarehouseMapping.class);
             MockedStatic<DomainEventFactory> defMock = mockStatic(DomainEventFactory.class)) {

            mapMock.when(() -> WarehouseMapping.toUpdatedEvent(existing)).thenReturn(payload);
            defMock.when(() -> DomainEventFactory.wrap(DomainEventType.WAREHOUSE_UPDATED, id, payload))
                    .thenReturn(domainEvent);

            useCase.handle(id, cmd);

            // Verifica atualizações
            assertEquals("Novo Nome", existing.getName());
            assertEquals("Rua B, 456", existing.getAddress().getStreet());
            assertEquals("São Paulo", existing.getAddress().getCity());
            assertEquals("SP", existing.getAddress().getState());
            assertEquals("BR", existing.getAddress().getCountry());
            assertEquals("02000-000", existing.getAddress().getPostalCode());
            assertEquals("+5511988887777", existing.getPhone().getValue());

            verify(repository).save(existing);
            verify(publisher).publish(domainEvent);
            verifyNoMoreInteractions(repository, publisher);
        }
    }

    @Test
    void handle_whenNotFound_shouldThrowBusinessException() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());

        UpdateWarehouseCommand cmd = new UpdateWarehouseCommand(
                UUID.randomUUID(), "Nome", "Rua", "Cidade", "UF", "BR", "CEP", "fone"
        );

        assertThrows(CommandBusinessException.class, () -> useCase.handle(id, cmd));
        verify(repository, never()).save(any());
    }
}
