package com.kluniversity.cloud09.controller;

import com.kluniversity.cloud09.dto.EventResponseDto;
import com.kluniversity.cloud09.dto.EventSubmissionRequest;
import com.kluniversity.cloud09.entity.EventEntity;
import com.kluniversity.cloud09.repository.EventRepository;
import com.kluniversity.cloud09.service.BaselinePipelineService;
import com.kluniversity.cloud09.service.ServerlessPipelineService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/events")
@RequiredArgsConstructor
@Slf4j
public class EventController {

    private final ServerlessPipelineService serverlessPipelineService;
    private final BaselinePipelineService baselinePipelineService;
    private final EventRepository eventRepository;

    @PostMapping
    public ResponseEntity<EventResponseDto> submitEvent(@Valid @RequestBody EventSubmissionRequest request) {
        log.info("[API] Ingestion request received. Type: {}, Pipeline: {}", request.getEventType(), request.getPipelineType());
        if ("BASELINE".equalsIgnoreCase(request.getPipelineType())) {
            EventResponseDto response = baselinePipelineService.processBaselineEvent(request);
            return ResponseEntity.ok(response);
        } else {
            EventResponseDto response = serverlessPipelineService.processServerlessEvent(request);
            return ResponseEntity.ok(response);
        }
    }

    @PostMapping("/batch")
    public ResponseEntity<List<EventResponseDto>> submitBatchEvents(
            @RequestParam(defaultValue = "10") int count,
            @RequestParam(defaultValue = "SERVERLESS") String pipelineType) {

        log.info("[API] Batch ingestion request received. Count: {}, Pipeline: {}", count, pipelineType);
        List<EventResponseDto> responses = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            EventSubmissionRequest req = new EventSubmissionRequest();
            req.setEventType("TELEMETRY_STREAM");
            req.setSourceSystem("SENSOR_GRID_NODE_" + (i % 5 + 1));
            req.setPayload("{\"temperature\":" + (20 + (i % 15)) + ",\"humidity\":" + (45 + (i % 30)) + ",\"readingIndex\":" + i + "}");
            req.setPipelineType(pipelineType);

            if ("BASELINE".equalsIgnoreCase(pipelineType)) {
                responses.add(baselinePipelineService.processBaselineEvent(req));
            } else {
                responses.add(serverlessPipelineService.processServerlessEvent(req));
            }
        }
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{eventId}")
    public ResponseEntity<EventResponseDto> getEventByEventId(@PathVariable String eventId) {
        EventEntity entity = eventRepository.findByEventId(eventId)
                .orElseThrow(() -> new IllegalArgumentException("Event not found: " + eventId));
        return ResponseEntity.ok(serverlessPipelineService.mapToDto(entity));
    }

    @GetMapping
    public ResponseEntity<List<EventResponseDto>> getAllEvents(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        Page<EventEntity> eventPage = eventRepository.findAll(PageRequest.of(page, size));
        List<EventResponseDto> dtoList = eventPage.getContent().stream()
                .map(serverlessPipelineService::mapToDto)
                .toList();
        return ResponseEntity.ok(dtoList);
    }

    @PostMapping("/replay/{eventId}")
    public ResponseEntity<EventResponseDto> replayEvent(@PathVariable String eventId) {
        log.info("[API] Manual replay requested for eventId: {}", eventId);
        EventResponseDto replayed = serverlessPipelineService.replayEvent(eventId);
        return ResponseEntity.ok(replayed);
    }
}
