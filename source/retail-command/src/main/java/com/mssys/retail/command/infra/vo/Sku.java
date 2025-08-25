package com.mssys.retail.command.infra.vo;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.Value;

@Value
@Embeddable
@NoArgsConstructor(force = true, access = AccessLevel.PROTECTED)
public class Sku {

    @Column(name = "sku", length = 64, nullable = false)
    String value;

    @Builder
    public Sku(String value) {
        if (value == null) throw new IllegalArgumentException("SKU cannot be null");
        String s = value.trim().toUpperCase();
        s = s.replaceAll("\\s+", "");

        if (!s.matches("^[A-Z0-9][A-Z0-9._-]{1,63}$")) {
            throw new IllegalArgumentException("Invalid SKU: " + value);
        }
        this.value = s;
    }

    @Override public String toString() { return value; }
}
