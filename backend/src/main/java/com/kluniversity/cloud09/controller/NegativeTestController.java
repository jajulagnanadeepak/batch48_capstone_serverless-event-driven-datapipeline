package com.kluniversity.cloud09.controller;

import com.kluniversity.cloud09.dto.NegativeTestResultDto;
import com.kluniversity.cloud09.service.NegativeTestEngine;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/negative-tests")
@RequiredArgsConstructor
public class NegativeTestController {

    private final NegativeTestEngine negativeTestEngine;

    @PostMapping("/run/{testId}")
    public ResponseEntity<NegativeTestResultDto> runTest(@PathVariable String testId) {
        NegativeTestResultDto result = negativeTestEngine.executeNegativeTest(testId);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/history")
    public ResponseEntity<List<NegativeTestResultDto>> getTestHistory() {
        return ResponseEntity.ok(negativeTestEngine.getAllTestResults());
    }
}
