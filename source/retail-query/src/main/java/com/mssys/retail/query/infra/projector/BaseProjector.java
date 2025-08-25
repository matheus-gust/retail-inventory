package com.mssys.retail.query.infra.projector;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

public class BaseProjector {

    ZoneId zone = ZoneId.of("America/Sao_Paulo");

    public LocalDateTime instantToLocalDateTime(Instant inst) {
        return inst.atZone(zone).toLocalDateTime();
    }

    public ObjectMapper om = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    protected static Integer safeAdd(Integer a, Integer b) {
        Integer x = (a == null ? 0 : a) + (b == null ? 0 : b);
        return Math.max(0, x);
    }
    protected static Integer safeSub(Integer a, Integer b) {
        Integer x = (a == null ? 0 : a) - (b == null ? 0 : b);
        return Math.max(0, x);
    }

    protected static Integer intOrNull(JsonNode n, String... keys) {
        for (String k : keys) if (n.hasNonNull(k)) return Integer.valueOf(n.get(k).asInt());
        return null;
    }
}
