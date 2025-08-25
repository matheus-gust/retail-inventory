package com.mssys.retail.query.infra.messaging;

import com.mssys.retail.query.domain.model.ProcessedEvent;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IdempotentEventServiceTest {

    @Mock ProcessedEventRepository repo;
    @InjectMocks IdempotentEventService service;

    @Test
    void alreadyProcessed_deveDelegarParaExists() {
        when(repo.existsByTopicAndPartitionIdAndOffsetValue("t", 1, 99L)).thenReturn(true);

        boolean result = service.alreadyProcessed("t", 1, 99L);

        verify(repo).existsByTopicAndPartitionIdAndOffsetValue("t", 1, 99L);
        assertThat(result).isTrue();
    }

    @Test
    void markProcessed_deveSalvarEntidadeComCampos() {
        service.markProcessed("t", 2, 123L);
        ArgumentCaptor<ProcessedEvent> cap = ArgumentCaptor.forClass(ProcessedEvent.class);
        verify(repo).save(cap.capture());

        ProcessedEvent e = cap.getValue();
        assertThat(e.getTopic()).isEqualTo("t");
        assertThat(e.getPartitionId()).isEqualTo(2);
        assertThat(e.getOffsetValue()).isEqualTo(123L);
    }
}
