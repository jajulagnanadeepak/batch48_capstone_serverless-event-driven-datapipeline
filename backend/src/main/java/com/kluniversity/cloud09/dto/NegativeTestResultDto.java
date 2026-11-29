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
public class NegativeTestResultDto {
    private Long id;
    private String testId;
    private String title;
    private String precondition;
    private String expectedResult;
    private String observedResult;
    private boolean passed;
    private long recoveryTimeMs;
    private String residualRisk;
    private String logs;
    private LocalDateTime timestamp;
}
