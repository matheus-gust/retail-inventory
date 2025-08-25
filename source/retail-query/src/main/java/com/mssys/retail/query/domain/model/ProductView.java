package com.mssys.retail.query.domain.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "vw_product",
        indexes = {
                @Index(name = "idx_vw_product_sku", columnList = "sku"),
                @Index(name = "idx_vw_product_ean", columnList = "ean")
        })
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductView {
    @Id
    private UUID id;

    @Column(nullable = false, length = 60)
    private String sku;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(length = 1000)
    private String description;

    @Column(length = 100)
    private String category;

    @Column(length = 100)
    private String brand;

    @Column(length = 100)
    private String model;

    @Column(length = 60)
    private String ean;

    @Column(precision = 19, scale = 2)
    private BigDecimal priceAmount;

    @Column(length = 3)
    private String priceCurrency;
}

