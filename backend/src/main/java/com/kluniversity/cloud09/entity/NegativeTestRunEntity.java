package com.kluniversity.cloud09.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "negative_test_runs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NegativeTestRunEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "test_id", nullable = false, length = 16)
    private String testId; // NT-1, NT-2, NT-3, NT-4, NT-5

    @Column(name = "title", nullable = false, length = 128)
    private String title;

    @Column(name = "precondition", nullable = false, columnDefinition = "TEXT")
    private String precondition;

    @Column(name = "expected_result", nullable = false, columnDefinition = "TEXT")
    private String expectedResult;

    @Column(name = "observed_result", nullable = false, columnDefinition = "TEXT")
    private String observedResult;

    @Column(name = "passed", nullable = false)
    private Boolean passed;

    @Column(name = "recovery_time_ms", nullable = false)
    private Long recoveryTimeMs;

    @Column(name = "residual_risk", nullable = false, length = 64)
    private String residualRisk;

    @Column(name = "logs", nullable = false, columnDefinition = "TEXT")
    private String logs;

    @Column(name = "timestamp", nullable = false)
    private LocalDateTime timestamp;

    @PrePersist
    protected void onCreate() {
        if (this.timestamp == null) {
            this.timestamp = LocalDateTime.now();
        }
    }
}
