package com.mssys.retail.command.infra.persistence.entity;

import com.mssys.retail.command.infra.vo.BatchNumber;
import com.mssys.retail.command.infra.vo.Location;
import com.mssys.retail.command.infra.vo.Quantity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(
        name = "inventory",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_inventory_prod_wh", columnNames = {"product_id", "warehouse_id"})
        }
)
public class InventoryEntity {

    @Id
    private UUID id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private ProductEntity product;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "warehouse_id", nullable = false)
    private WarehouseEntity warehouse;
    @Embedded @AttributeOverride(name="value", column=@Column(name="quantity_available",  nullable=false))
    private Quantity quantityAvailable;
    @Embedded @AttributeOverride(name="value", column=@Column(name="quantity_reserved",   nullable=false))
    private Quantity quantityReserved;
    @Embedded @AttributeOverride(name="value", column=@Column(name="quantity_damaged",   nullable=false))
    private Quantity quantityDamaged;
    @Embedded @AttributeOverride(name="value", column=@Column(name="minimum_stock_level", nullable=false))
    private Quantity minimumStockLevel;
    @Embedded @AttributeOverride(name="value", column=@Column(name="maximum_stock_level", nullable=false))
    private Quantity maximumStockLevel;

    @Column(name = "last_restock_date")
    private LocalDateTime lastRestockDate;

    @Column(name = "last_sale_date")
    private LocalDateTime lastSaleDate;

    @Column(name = "lead_time_days")
    private Integer leadTimeDays;

    @Embedded
    private Location location;

    @Embedded
    private BatchNumber batchNumber;

    @Column(name = "expiration_date")
    private LocalDateTime expirationDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @Builder.Default
    private Status status = Status.ACTIVE;
}
