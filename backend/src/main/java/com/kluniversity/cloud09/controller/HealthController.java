package com.kluniversity.cloud09.controller;

import com.kluniversity.cloud09.repository.EventRepository;
import com.kluniversity.cloud09.service.AwsIntegrationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/health")
@RequiredArgsConstructor
public class HealthController {

    private final EventRepository eventRepository;
    private final AwsIntegrationService awsIntegrationService;

    @GetMapping
    public ResponseEntity<Map<String, Object>> getHealthStatus() {
        boolean dbHealthy = false;
        try {
            eventRepository.count();
            dbHealthy = true;
        } catch (Exception ignored) {}

        boolean awsConfigured = awsIntegrationService.isRealAwsConfigured();

        Map<String, Object> health = Map.of(
                "status", dbHealthy ? "UP" : "DEGRADED",
                "mysqlConnected", dbHealthy,
                "awsConfigured", awsConfigured,
                "timestamp", System.currentTimeMillis()
        );

        return ResponseEntity.ok(health);
    }
}
