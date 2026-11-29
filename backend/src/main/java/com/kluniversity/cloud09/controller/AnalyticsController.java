package com.kluniversity.cloud09.controller;

import com.kluniversity.cloud09.dto.AnalyticsSummaryDto;
import com.kluniversity.cloud09.dto.KpiComparisonDto;
import com.kluniversity.cloud09.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @GetMapping("/summary")
    public ResponseEntity<AnalyticsSummaryDto> getAnalyticsSummary() {
        return ResponseEntity.ok(analyticsService.getAnalyticsSummary());
    }

    @GetMapping("/kpi-comparison")
    public ResponseEntity<List<KpiComparisonDto>> getKpiComparisons() {
        return ResponseEntity.ok(analyticsService.getKpiComparisons());
    }
}
