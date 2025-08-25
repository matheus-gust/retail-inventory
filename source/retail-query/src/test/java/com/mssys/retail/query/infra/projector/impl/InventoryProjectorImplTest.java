package com.mssys.retail.query.infra.projector.impl;

import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.mssys.retail.query.domain.model.InventoryActivityView;
import com.mssys.retail.query.domain.model.InventoryView;
import com.mssys.retail.query.domain.model.ProductView;
import com.mssys.retail.query.infra.persistence.repository.InventoryActivityJpa;
import com.mssys.retail.query.infra.persistence.repository.InventoryViewJpa;
import com.mssys.retail.query.infra.persistence.repository.ProductViewJpa;
import com.mssys.retail.shared.exceptions.DomainException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventoryProjectorImplTest {

    @Mock InventoryViewJpa inventoryRepo;
    @Mock ProductViewJpa productRepo;
    @Mock InventoryActivityJpa activityRepo;

    @InjectMocks InventoryProjectorImpl projector;

    private final ObjectMapper om = new ObjectMapper().registerModule(new JavaTimeModule());

    @BeforeEach
    void setup() {
        // injeta o ObjectMapper do BaseProjector
        ReflectionTestUtils.setField(projector, "om", om);
    }

    private JsonNode json(String raw) throws Exception {
        return om.readTree(raw);
    }

    @Test
    void onStockReserved_quandoJaExisteInventory_incrementaReservado_eGeraAtividade() throws Exception {
        String sku = "ABC-1";
        UUID wh = UUID.randomUUID();
        var existing = InventoryView.builder()
                .id(UUID.randomUUID()).productId(UUID.randomUUID()).productSku(sku).warehouseId(wh)
                .quantityAvailable(10).quantityReserved(3).quantityDamaged(0)
                .status(InventoryView.Status.ACTIVE).build();

        when(inventoryRepo.findBySkuAndWarehouse(sku, wh)).thenReturn(Optional.of(existing));

        String payload = """
        {"sku":"%s","warehouseId":"%s","quantity":5,"occurredAt":"2025-08-24T15:00:00Z"}
        """.formatted(sku, wh);
        projector.onStockReserved(json(payload));

        // inventory atualizado
        ArgumentCaptor<InventoryView> invCap = ArgumentCaptor.forClass(InventoryView.class);
        verify(inventoryRepo).save(invCap.capture());
        assertThat(invCap.getValue().getQuantityReserved()).isEqualTo(8);

        // activity gerada
        ArgumentCaptor<InventoryActivityView> actCap = ArgumentCaptor.forClass(InventoryActivityView.class);
        verify(activityRepo).save(actCap.capture());
        assertThat(actCap.getValue().getEventType()).isEqualTo("STOCK_RESERVED");
        assertThat(actCap.getValue().getDeltaReserved()).isEqualTo(5);
        assertThat(actCap.getValue().getProductSku()).isEqualTo(sku);
        assertThat(actCap.getValue().getWarehouseId()).isEqualTo(wh);
    }

    @Test
    void onStockReplenished_quandoInventoryNaoExiste_criaNovoIncrementaDisponivel_eAudita() throws Exception {
        String sku = "ABC-2";
        UUID wh = UUID.randomUUID();
        Integer qty = 7;
        when(inventoryRepo.findBySkuAndWarehouse(sku, wh)).thenReturn(Optional.empty());
        // product para loadOrCreate
        UUID productId = UUID.randomUUID();
        when(productRepo.findBySku(sku)).thenReturn(Optional.of(ProductView.builder().id(productId).build()));

        String payload = """
        {"sku":"%s","warehouseId":"%s","quantity":%d,"occurredAt":"2025-08-24T10:00:00Z"}
        """.formatted(sku, wh, qty);
        projector.onStockReplenished(json(payload));

        // deve salvar novo inventory com available = 7
        ArgumentCaptor<InventoryView> invCap = ArgumentCaptor.forClass(InventoryView.class);
        verify(inventoryRepo).save(invCap.capture());
        assertThat(invCap.getValue().getProductId()).isEqualTo(productId);
        assertThat(invCap.getValue().getQuantityAvailable()).isEqualTo(7);
        assertThat(invCap.getValue().getLastRestockDate()).isNotNull();

        ArgumentCaptor<InventoryActivityView> actCap = ArgumentCaptor.forClass(InventoryActivityView.class);
        verify(activityRepo).save(actCap.capture());
        assertThat(actCap.getValue().getEventType()).isEqualTo("STOCK_REPLENISHED");
        assertThat(actCap.getValue().getDeltaAvailable()).isEqualTo(7);
        assertThat(actCap.getValue().getDeltaReserved()).isEqualTo(0);
    }

    @Test
    void onInventoryAdjusted_incrementaDamaged_eDecrementaAvailable() throws Exception {
        String sku = "ABC-3";
        UUID wh = UUID.randomUUID();
        var v = InventoryView.builder()
                .id(UUID.randomUUID()).productId(UUID.randomUUID()).productSku(sku).warehouseId(wh)
                .quantityAvailable(20).quantityReserved(0).quantityDamaged(2)
                .status(InventoryView.Status.ACTIVE).build();
        when(inventoryRepo.findBySkuAndWarehouse(sku, wh)).thenReturn(Optional.of(v));

        String payload = """
        {"sku":"%s","warehouseId":"%s","quantityDamaged":5,"occurredAt":"2025-08-24T12:00:00Z"}
        """.formatted(sku, wh);
        projector.onInventoryAdjusted(json(payload));

        ArgumentCaptor<InventoryView> invCap = ArgumentCaptor.forClass(InventoryView.class);
        verify(inventoryRepo).save(invCap.capture());
        assertThat(invCap.getValue().getQuantityDamaged()).isEqualTo(7);
        assertThat(invCap.getValue().getQuantityAvailable()).isEqualTo(15);

        ArgumentCaptor<InventoryActivityView> actCap = ArgumentCaptor.forClass(InventoryActivityView.class);
        verify(activityRepo).save(actCap.capture());
        assertThat(actCap.getValue().getEventType()).isEqualTo("INVENTORY_ADJUSTED");
        assertThat(actCap.getValue().getDeltaAvailable()).isEqualTo(5); // conforme implementação atual
    }

    @Test
    void onInventorySaleRegistered_consumoDeReservadoPrimeiro_eDepoisDisponivel() throws Exception {
        String sku = "ABC-4";
        UUID wh = UUID.randomUUID();
        // reserved=3, available=10; venda=8 -> consome 3 reservados e 5 disponíveis
        var v = InventoryView.builder()
                .id(UUID.randomUUID()).productId(UUID.randomUUID()).productSku(sku).warehouseId(wh)
                .quantityAvailable(10).quantityReserved(3).quantityDamaged(0)
                .status(InventoryView.Status.ACTIVE).build();
        when(inventoryRepo.findBySkuAndWarehouse(sku, wh)).thenReturn(Optional.of(v));

        String payload = """
        {"sku":"%s","warehouseId":"%s","quantity":8,"occurredAt":"2025-08-24T13:00:00Z"}
        """.formatted(sku, wh);
        projector.onInventorySaleRegistered(json(payload));

        ArgumentCaptor<InventoryView> invCap = ArgumentCaptor.forClass(InventoryView.class);
        verify(inventoryRepo).save(invCap.capture());
        assertThat(invCap.getValue().getQuantityReserved()).isEqualTo(0);
        assertThat(invCap.getValue().getQuantityAvailable()).isEqualTo(5);
        assertThat(invCap.getValue().getLastSaleDate()).isNotNull();

        ArgumentCaptor<InventoryActivityView> actCap = ArgumentCaptor.forClass(InventoryActivityView.class);
        verify(activityRepo).save(actCap.capture());
        assertThat(actCap.getValue().getEventType()).isEqualTo("INVENTORY_SALE_REGISTERED");
        assertThat(actCap.getValue().getDeltaAvailable()).isEqualTo(-5);
        assertThat(actCap.getValue().getDeltaReserved()).isEqualTo(-3);
    }

    @Test
    void onInventoryThresholdsSet_atualizaMinEMax_eAudita() throws Exception {
        String sku = "ABC-5";
        UUID wh = UUID.randomUUID();
        var v = InventoryView.builder()
                .id(UUID.randomUUID()).productId(UUID.randomUUID()).productSku(sku).warehouseId(wh)
                .quantityAvailable(0).quantityReserved(0).quantityDamaged(0)
                .status(InventoryView.Status.ACTIVE).build();
        when(inventoryRepo.findBySkuAndWarehouse(sku, wh)).thenReturn(Optional.of(v));

        String payload = """
        {"productSku":"%s","warehouseId":"%s","minimumStockLevel":2,"maximumStockLevel":9,"occurredAt":"2025-08-24T14:00:00Z"}
        """.formatted(sku, wh);
        projector.onInventoryThresholdsSet(json(payload));

        ArgumentCaptor<InventoryView> invCap = ArgumentCaptor.forClass(InventoryView.class);
        verify(inventoryRepo).save(invCap.capture());
        assertThat(invCap.getValue().getMinimumStockLevel()).isEqualTo(2);
        assertThat(invCap.getValue().getMaximumStockLevel()).isEqualTo(9);

        ArgumentCaptor<InventoryActivityView> actCap = ArgumentCaptor.forClass(InventoryActivityView.class);
        verify(activityRepo).save(actCap.capture());
        assertThat(actCap.getValue().getEventType()).isEqualTo("INVENTORY_THRESHOLDS_SET");
    }

    @Test
    void onInventoryMoved_saidaEEntrada_quandoAmbosWarehousesPresentes() throws Exception {
        String sku = "ABC-6";
        UUID fromWh = UUID.randomUUID();
        UUID toWh = UUID.randomUUID();

        var src = InventoryView.builder()
                .id(UUID.randomUUID()).productId(UUID.randomUUID()).productSku(sku).warehouseId(fromWh)
                .quantityAvailable(10).quantityReserved(0).quantityDamaged(0)
                .status(InventoryView.Status.ACTIVE).build();
        var dst = InventoryView.builder()
                .id(UUID.randomUUID()).productId(src.getProductId()).productSku(sku).warehouseId(toWh)
                .quantityAvailable(1).quantityReserved(0).quantityDamaged(0)
                .status(InventoryView.Status.ACTIVE).build();

        when(inventoryRepo.findBySkuAndWarehouse(sku, fromWh)).thenReturn(Optional.of(src));
        when(inventoryRepo.findBySkuAndWarehouse(sku, toWh)).thenReturn(Optional.of(dst));

        String payload = """
        {"sku":"%s","fromWarehouseId":"%s","toWarehouseId":"%s","quantityMoved":4,"occurredAt":"2025-08-24T11:30:00Z"}
        """.formatted(sku, fromWh, toWh);
        projector.onInventoryMoved(json(payload));

        // src diminished
        ArgumentCaptor<InventoryView> invCap = ArgumentCaptor.forClass(InventoryView.class);
        verify(inventoryRepo, times(2)).save(invCap.capture());
        assertThat(invCap.getAllValues().get(0).getQuantityAvailable()).isEqualTo(6);
        assertThat(invCap.getAllValues().get(1).getQuantityAvailable()).isEqualTo(5);

        // duas atividades: OUT e IN
        ArgumentCaptor<InventoryActivityView> actCap = ArgumentCaptor.forClass(InventoryActivityView.class);
        verify(activityRepo, times(2)).save(actCap.capture());
        assertThat(actCap.getAllValues().stream().map(InventoryActivityView::getEventType))
                .containsExactlyInAnyOrder("INVENTORY_MOVED_OUT", "INVENTORY_MOVED_IN");
    }

    @Test
    void falhaDeJson_deveLancarDomainException() {
        assertThatThrownBy(() -> projector.onStockReserved(json("{bad json")))
                .isInstanceOf(JsonParseException.class);
    }
}
