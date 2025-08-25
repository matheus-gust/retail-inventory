package com.mssys.retail.command.infra.persistence.entity;

import com.mssys.retail.command.infra.vo.Ean;
import com.mssys.retail.command.infra.vo.Price;
import com.mssys.retail.command.infra.vo.Sku;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "product", indexes = {
        @Index(name = "idx_product_sku", columnList = "sku"),
        @Index(name = "idx_product_ean", columnList = "ean")
})
public class ProductEntity {

    @Id
    private UUID id;

    @Embedded
    private Sku sku;

    @Column(name = "name", nullable = false, length = 200)
    private String name;

    @Column(name = "description", length = 1000)
    private String description;

    @Column(name = "category", length = 100)
    private String category;

    @Embedded
    private Price price;

    @Column(name = "brand", length = 100)
    private String brand;

    @Column(name = "model", length = 100)
    private String model;

    @Embedded
    private Ean ean;
}
