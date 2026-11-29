package com.kluniversity.cloud09.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "events", indexes = {
    @Index(name = "idx_event_id", columnList = "eventId"),
    @Index(name = "idx_correlation_id", columnList = "correlationId"),
    @Index(name = "idx_status", columnList = "status"),
    @Index(name = "idx_pipeline_type", columnList = "pipelineType")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EventEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "event_id", nullable = false, unique = true, length = 64)
    private String eventId;

    @Column(name = "correlation_id", nullable = false, unique = true, length = 64)
    private String correlationId;

    @Column(name = "event_type", nullable = false, length = 64)
    private String eventType;

    @Column(name = "source_system", nullable = false, length = 64)
    private String sourceSystem;

    @Column(name = "payload", nullable = false, columnDefinition = "TEXT")
    private String payload;

    @Column(name = "transformed_payload", columnDefinition = "TEXT")
    private String transformedPayload;

    @Column(name = "status", nullable = false, length = 32)
    private String status; // RECEIVED, QUEUED, PROCESSING, PROCESSED, FAILED, REPLAYED

    @Column(name = "pipeline_type", nullable = false, length = 32)
    private String pipelineType; // BASELINE, SERVERLESS

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "processing_time_ms")
    private Long processingTimeMs;

    @Column(name = "s3_raw_uri", length = 512)
    private String s3RawUri;

    @Column(name = "s3_processed_uri", length = 512)
    private String s3ProcessedUri;

    @Column(name = "retry_count")
    private Integer retryCount;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        if (this.retryCount == null) this.retryCount = 0;
        if (this.processingTimeMs == null) this.processingTimeMs = 0L;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
