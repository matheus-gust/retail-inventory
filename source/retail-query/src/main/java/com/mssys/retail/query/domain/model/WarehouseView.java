package com.mssys.retail.query.domain.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "vw_warehouse",
        indexes = {
                @Index(name = "idx_vw_wh_city", columnList = "city"),
                @Index(name = "idx_vw_wh_state", columnList = "state")
        })
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WarehouseView {
    @Id
    private UUID id;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(length = 255)
    private String address;
    @Column(length = 80)
    private String city;
    @Column(length = 80)
    private String state;
    @Column(length = 80)
    private String country;
    @Column(length = 20)
    private String postalCode;
    @Column(length = 40)
    private String phone;
}
