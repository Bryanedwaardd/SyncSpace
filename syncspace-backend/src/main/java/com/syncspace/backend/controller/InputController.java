package com.syncspace.backend.controller;

import com.syncspace.backend.entity.Schedule;
import com.syncspace.backend.service.ScheduleService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/input")
public class InputController {

    private final ScheduleService scheduleService;

    public InputController(ScheduleService scheduleService) {
        this.scheduleService = scheduleService;
    }

    // Endpoint AI Terpusat
    @PostMapping("/parse")
    public ResponseEntity<Schedule> parseInput(
            @RequestParam Long workspaceId,
            @RequestParam Long userId,
            @RequestParam(required = false) Long assignedTo,
            @RequestBody String rawText) {
        Schedule saved = scheduleService.parseAndSaveSchedule(workspaceId, userId, assignedTo, rawText);
        return new ResponseEntity<>(saved, HttpStatus.CREATED);
    }
}