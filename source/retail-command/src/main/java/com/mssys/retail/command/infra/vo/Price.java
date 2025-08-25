package com.mssys.retail.command.infra.vo;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Value
@Builder
@Embeddable
@NoArgsConstructor(force = true)
public class Price {
    @Column(name = "price", precision = 19, scale = 2)
    BigDecimal amount;

    public Price(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) < 0)
            throw new IllegalArgumentException("Price cannot be negative");
        this.amount = amount.setScale(2, RoundingMode.HALF_UP);
    }

    public Price add(BigDecimal inc) { return new Price(amount.add(inc)); }
    public Price multiply(int qty) { return new Price(amount.multiply(BigDecimal.valueOf(qty))); }
    @Override public String toString() { return amount.toPlainString(); }
}
