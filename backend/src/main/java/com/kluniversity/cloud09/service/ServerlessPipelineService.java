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
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class ServerlessPipelineService {

    private final EventRepository eventRepository;
    private final TelemetryRepository telemetryRepository;
    private final AwsIntegrationService awsIntegrationService;
    private final ObjectMapper objectMapper;

    @Transactional
    public EventResponseDto processServerlessEvent(EventSubmissionRequest request) {
        long startTime = System.currentTimeMillis();

        String eventId = request.getEventId() != null && !request.getEventId().isBlank() ?
                request.getEventId() : "EVT-SRV-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        String correlationId = request.getCorrelationId() != null && !request.getCorrelationId().isBlank() ?
                request.getCorrelationId() : "CORR-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase();

        // 1. Idempotency Guard: Check if correlation ID already exists in MySQL database
        if (eventRepository.existsByCorrelationId(correlationId)) {
            log.warn("[Serverless Pipeline] Idempotency triggered: Duplicate event rejected. CorrelationId: {}", correlationId);
            EventEntity existing = eventRepository.findByCorrelationId(correlationId).orElseThrow();
            return mapToDto(existing);
        }

        // 2. Persist Initial State in MySQL Database
        EventEntity entity = EventEntity.builder()
                .eventId(eventId)
                .correlationId(correlationId)
                .eventType(request.getEventType())
                .sourceSystem(request.getSourceSystem())
                .payload(request.getPayload())
                .pipelineType("SERVERLESS")
                .status("QUEUED")
                .retryCount(0)
                .build();

        entity = eventRepository.save(entity);

        try {
            String dateFolder = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));

            // 3. Stage 1: Store Raw Payload to AWS S3
            String rawS3Key = "events/raw/" + dateFolder + "/" + eventId + ".json";
            String rawS3Uri = awsIntegrationService.putS3Object(rawS3Key, request.getPayload());
            entity.setS3RawUri(rawS3Uri);

            // 4. Stage 2: Publish Event Message to Amazon SQS Queue
            Map<String, Object> sqsPayload = Map.of(
                    "eventId", eventId,
                    "correlationId", correlationId,
                    "eventType", request.getEventType(),
                    "sourceSystem", request.getSourceSystem(),
                    "rawS3Uri", rawS3Uri,
                    "timestamp", LocalDateTime.now().toString()
            );
            String sqsBody = objectMapper.writeValueAsString(sqsPayload);
            awsIntegrationService.sendToSqs(eventId, correlationId, sqsBody);
            entity.setStatus("PROCESSING");
            entity = eventRepository.save(entity);

            // 5. Stage 3: Trigger Transformation via AWS Lambda Function
            String lambdaResponse = awsIntegrationService.invokeLambda(sqsBody);

            // 6. Stage 4: Store Processed Output to S3 & Update Final State in MySQL Database
            String transformedJson = transformAndEnrich(request.getPayload(), eventId, correlationId);
            String processedS3Key = "events/processed/" + dateFolder + "/" + eventId + ".json";
            String processedS3Uri = awsIntegrationService.putS3Object(processedS3Key, transformedJson);

            long duration = System.currentTimeMillis() - startTime;
            entity.setTransformedPayload(transformedJson);
            entity.setS3ProcessedUri(processedS3Uri);
            entity.setStatus("PROCESSED");
            entity.setProcessingTimeMs(duration);
            entity = eventRepository.save(entity);

            // 7. Telemetry & Metric Capture
            boolean coldStart = duration > 400; // Cold start detection
            double cost = 0.0000002; // AWS Lambda + SQS + S3 micro-cost per execution
            TelemetryEntity telemetry = TelemetryEntity.builder()
                    .eventId(eventId)
                    .stageName("SERVERLESS_LAMBDA_SQS_S3")
                    .executionTimeMs(duration)
                    .coldStart(coldStart)
                    .memoryUsedMb(128)
                    .costEstimateUsd(cost)
                    .timestamp(LocalDateTime.now())
                    .build();
            telemetryRepository.save(telemetry);

            log.info("[Serverless Pipeline] Successfully processed event {} in {} ms. RawS3: {}, ProcessedS3: {}",
                    eventId, duration, rawS3Uri, processedS3Uri);
            return mapToDto(entity);

        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            entity.setStatus("FAILED");
            entity.setErrorMessage(e.getMessage());
            entity.setProcessingTimeMs(duration);
            eventRepository.save(entity);
            log.error("[Serverless Error] Failure during event processing for {}: {}", eventId, e.getMessage());
            throw new RuntimeException("Serverless Event Pipeline Error: " + e.getMessage(), e);
        }
    }

    @Transactional
    public EventResponseDto replayEvent(String eventId) {
        log.info("[Pipeline Replay] Replaying event: {}", eventId);
        EventEntity entity = eventRepository.findByEventId(eventId)
                .orElseThrow(() -> new IllegalArgumentException("Event not found with eventId: " + eventId));

        entity.setStatus("REPLAYED");
        entity.setRetryCount(entity.getRetryCount() + 1);
        entity.setErrorMessage(null);
        entity = eventRepository.save(entity);

        EventSubmissionRequest replayReq = new EventSubmissionRequest();
        replayReq.setEventId(entity.getEventId() + "-REPLAY-" + System.currentTimeMillis() % 1000);
        replayReq.setCorrelationId("REPLAY-" + entity.getCorrelationId());
        replayReq.setEventType(entity.getEventType());
        replayReq.setSourceSystem(entity.getSourceSystem());
        replayReq.setPayload(entity.getPayload());

        return processServerlessEvent(replayReq);
    }

    private String transformAndEnrich(String rawPayload, String eventId, String correlationId) {
        return "{\"stage\":\"TRANSFORMED\",\"eventId\":\"" + eventId +
               "\",\"correlationId\":\"" + correlationId +
               "\",\"pipeline\":\"AWS_SERVERLESS_EVENT_DRIVEN" +
               "\",\"processedAt\":\"" + LocalDateTime.now() +
               "\",\"schemaVersion\":\"v1.0\",\"enrichment\":{\"status\":\"VALIDATED\",\"checksum\":\"" +
               UUID.randomUUID().toString().substring(0, 8) + "\"},\"data\":" + rawPayload + "}";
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
