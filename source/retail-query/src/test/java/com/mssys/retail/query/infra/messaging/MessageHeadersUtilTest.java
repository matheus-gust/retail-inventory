package com.mssys.retail.query.infra.messaging;

import org.apache.kafka.common.header.internals.RecordHeaders;
import org.junit.jupiter.api.Test;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;

import static org.assertj.core.api.Assertions.assertThat;

class MessageHeadersUtilTest {

    @Test
    void copySpringToKafka_deveTransferirHeadersComoUtf8() {
        Message<String> msg = MessageBuilder.withPayload("x")
                .setHeader("h1", "v1")
                .setHeader("h2", 123) // vira "123"
                .build();

        var headers = new RecordHeaders();
        MessageHeadersUtil.copySpringToKafka(msg, headers);

        assertThat(new String(headers.lastHeader("h1").value())).isEqualTo("v1");
        assertThat(new String(headers.lastHeader("h2").value())).isEqualTo("123");
    }

    @Test
    void getHeaderAsString_quandoNaoExiste_retornaNull() {
        var headers = new RecordHeaders();
        assertThat(MessageHeadersUtil.getHeaderAsString(headers, "nope")).isNull();
    }

    @Test
    void getHeaderAsString_quandoExiste_retornaString() {
        var headers = new RecordHeaders().add("k", "v".getBytes());
        assertThat(MessageHeadersUtil.getHeaderAsString(headers, "k")).isEqualTo("v");
    }
}
