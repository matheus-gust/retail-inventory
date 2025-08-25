package com.mssys.retail.command.infra.vo;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.Value;
import lombok.Builder;

@Value
@Embeddable
@NoArgsConstructor(force = true, access = AccessLevel.PROTECTED) // requerido pelo JPA
public class Address {

    @Column(name = "address_street", length = 200)
    String street;

    @Column(name = "address_city", nullable = false, length = 100)
    String city;

    @Column(name = "address_state", length = 100)
    String state;

    @Column(name = "address_country", nullable = false, length = 100)
    String country;

    @Column(name = "address_postal_code", length = 32)
    String postalCode;

    @Builder
    public Address(String street, String city, String state, String country, String postalCode) {
        if (city == null || city.isBlank()) throw new IllegalArgumentException("City required");
        if (country == null || country.isBlank()) throw new IllegalArgumentException("Country required");

        this.street = blankToNull(trimOrNull(street));
        this.city = city.trim();
        this.state = blankToNull(trimOrNull(state));
        this.country = country.trim();
        this.postalCode = blankToNull(trimOrNull(postalCode));
    }

    private static String trimOrNull(String s) { return s == null ? null : s.trim(); }
    private static String blankToNull(String s) { return (s == null || s.isBlank()) ? null : s; }
}
