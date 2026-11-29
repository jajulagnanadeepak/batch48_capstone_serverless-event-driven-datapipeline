package com.kluniversity.cloud09.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KpiComparisonDto {
    private String id; // KPI-1 to KPI-6
    private String measure;
    private double baselineValue;
    private double serverlessValue;
    private String unit;
    private String targetRule;
    private boolean passed;
    private String statusText;
}
