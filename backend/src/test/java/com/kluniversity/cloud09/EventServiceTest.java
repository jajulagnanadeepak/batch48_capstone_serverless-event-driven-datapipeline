package com.kluniversity.cloud09;

import com.kluniversity.cloud09.dto.EventResponseDto;
import com.kluniversity.cloud09.dto.EventSubmissionRequest;
import com.kluniversity.cloud09.entity.EventEntity;
import com.kluniversity.cloud09.repository.EventRepository;
import com.kluniversity.cloud09.repository.TelemetryRepository;
import com.kluniversity.cloud09.service.AwsIntegrationService;
import com.kluniversity.cloud09.service.BaselinePipelineService;
import com.kluniversity.cloud09.service.ServerlessPipelineService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EventServiceTest {

    @Mock
    private EventRepository eventRepository;

    @Mock
    private TelemetryRepository telemetryRepository;

    @Mock
    private AwsIntegrationService awsIntegrationService;

    @InjectMocks
    private ServerlessPipelineService serverlessPipelineService;

    @InjectMocks
    private BaselinePipelineService baselinePipelineService;

    @BeforeEach
    void setUp() {
    }

    @Test
    void testBaselinePipelineProcessingSuccess() {
        EventSubmissionRequest request = new EventSubmissionRequest();
        request.setEventType("SENSOR_TEMP");
        request.setSourceSystem("UNIT_TEST");
        request.setPayload("{\"temp\":25}");
        request.setPipelineType("BASELINE");

        when(eventRepository.existsByCorrelationId(any())).thenReturn(false);
        when(eventRepository.save(any(EventEntity.class))).thenAnswer(invocation -> {
            EventEntity entity = invocation.getArgument(0);
            if (entity.getId() == null) entity.setId(1L);
            return entity;
        });

        EventResponseDto response = baselinePipelineService.processBaselineEvent(request);

        assertNotNull(response);
        assertEquals("BASELINE", response.getPipelineType());
        assertEquals("PROCESSED", response.getStatus());
        verify(eventRepository, atLeast(2)).save(any());
    }

    @Test
    void testServerlessPipelineIdempotency() {
        EventSubmissionRequest request = new EventSubmissionRequest();
        request.setCorrelationId("CORR-DUPLICATE-TEST");
        request.setEventType("SENSOR_HUMIDITY");
        request.setSourceSystem("UNIT_TEST");
        request.setPayload("{\"humidity\":60}");
        request.setPipelineType("SERVERLESS");

        EventEntity existing = EventEntity.builder()
                .id(99L)
                .eventId("EVT-EXISTING")
                .correlationId("CORR-DUPLICATE-TEST")
                .eventType("SENSOR_HUMIDITY")
                .sourceSystem("UNIT_TEST")
                .payload("{\"humidity\":60}")
                .pipelineType("SERVERLESS")
                .status("PROCESSED")
                .build();

        when(eventRepository.existsByCorrelationId("CORR-DUPLICATE-TEST")).thenReturn(true);
        when(eventRepository.findByCorrelationId("CORR-DUPLICATE-TEST")).thenReturn(Optional.of(existing));

        EventResponseDto response = serverlessPipelineService.processServerlessEvent(request);

        assertEquals("CORR-DUPLICATE-TEST", response.getCorrelationId());
        assertEquals("PROCESSED", response.getStatus());
        verify(awsIntegrationService, never()).sendToSqs(any(), any(), any());
    }
}
