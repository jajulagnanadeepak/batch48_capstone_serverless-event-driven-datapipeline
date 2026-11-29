package com.kluniversity.cloud09.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NegativeTestRequestDto {
    private String testId; // NT-1, NT-2, NT-3, NT-4, NT-5
    private String parameters;
}
