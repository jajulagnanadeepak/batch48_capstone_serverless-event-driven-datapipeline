package com.kluniversity.cloud09.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnalyticsSummaryDto {
    private long totalEvents;
    private long processedEvents;
    private long failedEvents;
    private long pendingEvents;
    private double successRatePercent;
    private double errorRatePercent;
    private double avgProcessingTimeMs;
    private double p95LatencyMs;
    private double throughputPerSec;
    private double recoveryRatePercent;
    private double estimatedCostUsd;
}
