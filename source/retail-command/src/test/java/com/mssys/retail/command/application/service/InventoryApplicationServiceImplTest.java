package com.mssys.retail.command.application.service;

import com.mssys.retail.command.application.command.inventory.*;
import com.mssys.retail.command.application.ports.in.inventory.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventoryApplicationServiceImplTest {

    @Mock private RestockInventoryUseCase restockUseCase;
    @Mock private ReserveInventoryUseCase reserveUseCase;
    @Mock private CancelReservationUseCase cancelReservationUseCase;
    @Mock private RegisterSaleUseCase registerSaleUseCase;
    @Mock private AdjustDamageUseCase adjustDamageUseCase;
    @Mock private SetThresholdsUseCase setThresholdsUseCase;
    @Mock private MoveStockUseCase moveStockUseCase;

    @InjectMocks
    private InventoryApplicationServiceImpl service;

    @Captor private ArgumentCaptor<RestockInventoryCommand> restockCaptor;
    @Captor private ArgumentCaptor<ReserveInventoryCommand> reserveCaptor;
    @Captor private ArgumentCaptor<CancelReservationCommand> cancelResCaptor;
    @Captor private ArgumentCaptor<RegisterSaleCommand> saleCaptor;
    @Captor private ArgumentCaptor<AdjustDamageCommand> adjustCaptor;
    @Captor private ArgumentCaptor<SetThresholdsCommand> thresholdsCaptor;
    @Captor private ArgumentCaptor<MoveStockCommand> moveCaptor;

    private RestockInventoryCommand restockCmd;
    private ReserveInventoryCommand reserveCmd;
    private CancelReservationCommand cancelReservationCmd;
    private RegisterSaleCommand registerSaleCmd;
    private AdjustDamageCommand adjustDamageCmd;
    private SetThresholdsCommand setThresholdsCmd;
    private MoveStockCommand moveStockCmd;

    @BeforeEach
    void setUp() {
        restockCmd = mock(RestockInventoryCommand.class);
        reserveCmd = mock(ReserveInventoryCommand.class);
        cancelReservationCmd = mock(CancelReservationCommand.class);
        registerSaleCmd = mock(RegisterSaleCommand.class);
        adjustDamageCmd = mock(AdjustDamageCommand.class);
        setThresholdsCmd = mock(SetThresholdsCommand.class);
        moveStockCmd = mock(MoveStockCommand.class);
    }

    @Test
    void restock_delegatesToUseCase() {
        service.restock(restockCmd);
        verify(restockUseCase).handle(restockCaptor.capture());
        verifyNoMoreInteractions(restockUseCase, reserveUseCase, cancelReservationUseCase,
                registerSaleUseCase, adjustDamageUseCase, setThresholdsUseCase, moveStockUseCase);
    }

    @Test
    void reserve_delegatesToUseCase() {
        service.reserve(reserveCmd);
        verify(reserveUseCase).handle(reserveCaptor.capture());
        verifyNoMoreInteractions(restockUseCase, reserveUseCase, cancelReservationUseCase,
                registerSaleUseCase, adjustDamageUseCase, setThresholdsUseCase, moveStockUseCase);
    }

    @Test
    void cancelReservation_delegatesToUseCase() {
        service.cancelReservation(cancelReservationCmd);
        verify(cancelReservationUseCase).handle(cancelResCaptor.capture());
        verifyNoMoreInteractions(restockUseCase, reserveUseCase, cancelReservationUseCase,
                registerSaleUseCase, adjustDamageUseCase, setThresholdsUseCase, moveStockUseCase);
    }

    @Test
    void registerSale_delegatesToUseCase() {
        service.registerSale(registerSaleCmd);
        verify(registerSaleUseCase).handle(saleCaptor.capture());
        verifyNoMoreInteractions(restockUseCase, reserveUseCase, cancelReservationUseCase,
                registerSaleUseCase, adjustDamageUseCase, setThresholdsUseCase, moveStockUseCase);
    }

    @Test
    void adjustDamage_delegatesToUseCase() {
        service.adjustDamage(adjustDamageCmd);
        verify(adjustDamageUseCase).handle(adjustCaptor.capture());
        verifyNoMoreInteractions(restockUseCase, reserveUseCase, cancelReservationUseCase,
                registerSaleUseCase, adjustDamageUseCase, setThresholdsUseCase, moveStockUseCase);
    }

    @Test
    void setThresholds_delegatesToUseCase() {
        service.setThresholds(setThresholdsCmd);
        verify(setThresholdsUseCase).handle(thresholdsCaptor.capture());
        verifyNoMoreInteractions(restockUseCase, reserveUseCase, cancelReservationUseCase,
                registerSaleUseCase, adjustDamageUseCase, setThresholdsUseCase, moveStockUseCase);
    }

    @Test
    void moveStock_delegatesToUseCase() {
        service.moveStock(moveStockCmd);
        verify(moveStockUseCase).handle(moveCaptor.capture());
        verifyNoMoreInteractions(restockUseCase, reserveUseCase, cancelReservationUseCase,
                registerSaleUseCase, adjustDamageUseCase, setThresholdsUseCase, moveStockUseCase);
    }

    @Test
    void anyUseCaseException_isPropagated() {
        doThrow(new IllegalStateException("boom")).when(restockUseCase).handle(any());
        org.junit.jupiter.api.Assertions.assertThrows(IllegalStateException.class,
                () -> service.restock(restockCmd));
    }
}
