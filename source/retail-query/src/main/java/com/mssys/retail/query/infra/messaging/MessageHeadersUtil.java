package com.mssys.retail.query.infra.messaging;

import org.apache.kafka.common.header.Headers;
import org.springframework.messaging.MessageHeaders;

import java.nio.charset.StandardCharsets;

import org.springframework.messaging.Message;

public final class MessageHeadersUtil {

    private MessageHeadersUtil() {}

    public static void copySpringToKafka(Message<?> msg, Headers headers) {
        MessageHeaders hm = msg.getHeaders();
        hm.forEach((k, v) -> {
            if (v != null) {
                headers.add(k, v.toString().getBytes(StandardCharsets.UTF_8));
            }
        });
    }

    public static String getHeaderAsString(Headers headers, String key) {
        var h = headers.lastHeader(key);
        if (h == null || h.value() == null) return null;
        return new String(h.value(), StandardCharsets.UTF_8);
    }

    public static final String HDR_EVENT_TYPE     = "eventType";
    public static final String HDR_AGGREGATE_TYPE = "aggregateType";
    public static final String HDR_AGGREGATE_ID   = "aggregateId";
    public static final String HDR_SCHEMA_VERSION = "schemaVersion";
    public static final String HDR_OCCURRED_AT    = "occurredAt";
    public static final String HDR_EVENT_ID       = "eventId";
}
