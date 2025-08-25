package com.mssys.retail.command.infra.vo;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.Value;

@Value
@Embeddable
@NoArgsConstructor(force = true) // exigido pelo JPA
public class PhoneNumber {

    @Column(name = "phone", length = 20, nullable = false)
    String value;

    /** Use o builder: PhoneNumber.builder().value("...").build() */
    @Builder
    public PhoneNumber(String value) {
        if (value == null) throw new IllegalArgumentException("Phone cannot be null");
        String s = value.trim();

        boolean hadPlus = s.startsWith("+");
        boolean had00   = s.startsWith("00");

        String digits = s.replaceAll("\\D", "");

        if (had00) {
            digits = digits.replaceFirst("^00", ""); // remove o 00 do começo
            hadPlus = true;
        }

        int len = digits.length();
        if (len < 8 || len > 15) {
            throw new IllegalArgumentException("Invalid phone number length: " + value);
        }

        this.value = hadPlus ? "+" + digits : digits;
    }

    @Override public String toString() { return value; }
}
