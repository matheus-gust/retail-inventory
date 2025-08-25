package com.mssys.retail.query.domain.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "vw_inventory_activity",
        indexes = @Index(name = "idx_act_sku_wh", columnList = "productSku,warehouseId"))
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class InventoryActivityView {
    @Id
    private UUID id;

    @Column(nullable = false, length = 60)
    private String eventType;

    private UUID productId;

    @Column(length = 60)
    private String productSku;

    private UUID warehouseId;

    private Integer deltaAvailable;
    private Integer deltaReserved;

    @Column(nullable = false)
    private LocalDateTime occurredAt;
}
