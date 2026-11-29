package com.kluniversity.cloud09.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "kpi_metrics")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KpiMetricEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "metric_name", nullable = false, length = 64)
    private String metricName;

    @Column(name = "baseline_value", nullable = false)
    private Double baselineValue;

    @Column(name = "serverless_value", nullable = false)
    private Double serverlessValue;

    @Column(name = "unit", nullable = false, length = 32)
    private String unit;

    @Column(name = "pass_rule", nullable = false, length = 128)
    private String passRule;

    @Column(name = "passed", nullable = false)
    private Boolean passed;

    @Column(name = "recorded_at", nullable = false)
    private LocalDateTime recordedAt;

    @PrePersist
    protected void onCreate() {
        if (this.recordedAt == null) {
            this.recordedAt = LocalDateTime.now();
        }
    }
}
