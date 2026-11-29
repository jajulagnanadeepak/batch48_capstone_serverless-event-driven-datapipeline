package com.kluniversity.cloud09.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EventResponseDto {
    private Long id;
    private String eventId;
    private String correlationId;
    private String eventType;
    private String sourceSystem;
    private String payload;
    private String transformedPayload;
    private String status;
    private String pipelineType;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Long processingTimeMs;
    private String s3RawUri;
    private String s3ProcessedUri;
    private Integer retryCount;
    private String errorMessage;
}
