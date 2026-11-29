package com.kluniversity.cloud09.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class EventSubmissionRequest {

    private String eventId;

    private String correlationId;

    @NotBlank(message = "Event type is required")
    private String eventType;

    @NotBlank(message = "Source system is required")
    private String sourceSystem;

    @NotBlank(message = "Payload is required")
    private String payload;

    private String pipelineType; // BASELINE or SERVERLESS (defaults to SERVERLESS)
}
