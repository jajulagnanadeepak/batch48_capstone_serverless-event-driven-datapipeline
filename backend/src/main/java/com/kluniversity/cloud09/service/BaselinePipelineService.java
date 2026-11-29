package com.kluniversity.cloud09.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kluniversity.cloud09.dto.EventSubmissionRequest;
import com.kluniversity.cloud09.dto.EventResponseDto;
import com.kluniversity.cloud09.entity.EventEntity;
import com.kluniversity.cloud09.entity.TelemetryEntity;
import com.kluniversity.cloud09.repository.EventRepository;
import com.kluniversity.cloud09.repository.TelemetryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class BaselinePipelineService {

    private final EventRepository eventRepository;
    private final TelemetryRepository telemetryRepository;
    private final ObjectMapper objectMapper;

    @Transactional
    public EventResponseDto processBaselineEvent(EventSubmissionRequest request) {
        long startTime = System.currentTimeMillis();

        String eventId = request.getEventId() != null && !request.getEventId().isBlank() ?
                request.getEventId() : "EVT-BASE-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        String correlationId = request.getCorrelationId() != null && !request.getCorrelationId().isBlank() ?
                request.getCorrelationId() : "CORR-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase();

        // Idempotency check
        if (eventRepository.existsByCorrelationId(correlationId)) {
            log.warn("[Baseline] Duplicate event rejected. CorrelationId: {}", correlationId);
            EventEntity existing = eventRepository.findByCorrelationId(correlationId).orElseThrow();
            return mapToDto(existing);
        }

        // 1. Ingest & Save initial record
        EventEntity entity = EventEntity.builder()
                .eventId(eventId)
                .correlationId(correlationId)
                .eventType(request.getEventType())
                .sourceSystem(request.getSourceSystem())
                .payload(request.getPayload())
                .pipelineType("BASELINE")
                .status("PROCESSING")
                .retryCount(0)
                .build();

        entity = eventRepository.save(entity);

        // 2. Baseline Synchronous Transformation
        try {
            String transformedJson = transformPayload(request.getPayload(), eventId, correlationId);
            entity.setTransformedPayload(transformedJson);
            entity.setStatus("PROCESSED");
            
            long duration = System.currentTimeMillis() - startTime;
            entity.setProcessingTimeMs(duration);
            entity = eventRepository.save(entity);

            // Record baseline telemetry
            TelemetryEntity telemetry = TelemetryEntity.builder()
                    .eventId(eventId)
                    .stageName("BASELINE_SYNC_STORE")
                    .executionTimeMs(duration)
                    .coldStart(false)
                    .memoryUsedMb(256)
                    .costEstimateUsd(0.000005) // Always-on idle server cost allocation per event
                    .timestamp(LocalDateTime.now())
                    .build();
            telemetryRepository.save(telemetry);

            log.info("[Baseline] Successfully processed event {} in {} ms", eventId, duration);
            return mapToDto(entity);
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            entity.setStatus("FAILED");
            entity.setErrorMessage(e.getMessage());
            entity.setProcessingTimeMs(duration);
            eventRepository.save(entity);
            log.error("[Baseline Error] Failed to process event {}: {}", eventId, e.getMessage());
            throw new RuntimeException("Baseline Pipeline Error: " + e.getMessage(), e);
        }
    }

    private String transformPayload(String rawPayload, String eventId, String correlationId) {
        try {
            return "{\"processedBy\":\"BaselineEngine\",\"eventId\":\"" + eventId +
                   "\",\"correlationId\":\"" + correlationId +
                   "\",\"timestamp\":\"" + LocalDateTime.now() +
                   "\",\"raw\":" + rawPayload + "}";
        } catch (Exception e) {
            return "{\"processedBy\":\"BaselineEngine\",\"eventId\":\"" + eventId +
                   "\",\"correlationId\":\"" + correlationId +
                   "\",\"timestamp\":\"" + LocalDateTime.now() +
                   "\",\"rawPayload\":\"" + rawPayload.replace("\"", "\\\"") + "\"}";
        }
    }

    public EventResponseDto mapToDto(EventEntity entity) {
        return EventResponseDto.builder()
                .id(entity.getId())
                .eventId(entity.getEventId())
                .correlationId(entity.getCorrelationId())
                .eventType(entity.getEventType())
                .sourceSystem(entity.getSourceSystem())
                .payload(entity.getPayload())
                .transformedPayload(entity.getTransformedPayload())
                .status(entity.getStatus())
                .pipelineType(entity.getPipelineType())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .processingTimeMs(entity.getProcessingTimeMs())
                .s3RawUri(entity.getS3RawUri())
                .s3ProcessedUri(entity.getS3ProcessedUri())
                .retryCount(entity.getRetryCount())
                .errorMessage(entity.getErrorMessage())
                .build();
    }
}
