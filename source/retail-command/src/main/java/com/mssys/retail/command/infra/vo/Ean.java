package com.mssys.retail.command.infra.vo;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;

@Value
@Builder
@Embeddable
@NoArgsConstructor(force = true)
public class Ean {
    @Column(name = "ean", length = 13)
    String value;

    public Ean(String value) {
        if (value == null || value.isBlank()) { this.value = null; return; }
        String v = value.replaceAll("\\s", "");
        if (!v.matches("^(\\d{8}|\\d{13})$")) throw new IllegalArgumentException("EAN must be 8 or 13 digits");
        this.value = v;
    }
    @Override public String toString() { return value; }
}
