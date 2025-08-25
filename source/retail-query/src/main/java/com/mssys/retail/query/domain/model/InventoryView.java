package com.mssys.retail.query.domain.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "vw_inventory",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_vw_inv_prod_wh", columnNames = {"productId", "warehouseId"})
        },
        indexes = {
                @Index(name = "idx_vw_inv_sku", columnList = "productSku"),
                @Index(name = "idx_vw_inv_wh",  columnList = "warehouseId"),
                @Index(name = "idx_vw_inv_exp", columnList = "expirationDate")
        })
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InventoryView {
    @Id
    private UUID id;

    @Column(nullable = false)
    private UUID productId;

    @Column(nullable = false, length = 60)
    private String productSku;

    @Column(nullable = false)
    private UUID warehouseId;

    @Column(nullable = false)
    private Integer quantityAvailable;

    @Column(nullable = false)
    private Integer quantityReserved;

    @Column(nullable = false)
    private Integer quantityDamaged;

    private Integer minimumStockLevel;
    private Integer maximumStockLevel;

    private LocalDateTime lastRestockDate;
    private LocalDateTime lastSaleDate;

    private Integer leadTimeDays;

    @Column(length = 60)
    private String location;

    @Column(length = 60)
    private String batchNumber;

    private LocalDateTime expirationDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status status;

    public enum Status { ACTIVE, INACTIVE, BLOCKED, EXPIRED }
}
