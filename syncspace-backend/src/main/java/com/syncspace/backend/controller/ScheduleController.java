package com.syncspace.backend.controller;

import com.syncspace.backend.entity.Schedule;
import com.syncspace.backend.service.ScheduleService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/schedules")
public class ScheduleController {
    private final ScheduleService scheduleService;

    public ScheduleController(ScheduleService scheduleService) {
        this.scheduleService = scheduleService;
    }

    // 1. Input To-Do / Schedule via Teks Chat
    @PostMapping("/parse-text")
    public ResponseEntity<Schedule> parseAndSaveSchedule(
            @RequestParam Long workspaceId,
            @RequestParam Long userId,
            @RequestParam(required = false) Long assignedTo,
            @RequestBody String rawText) {
        Schedule saved = scheduleService.parseAndSaveSchedule(workspaceId, userId, assignedTo, rawText);
        return new ResponseEntity<>(saved, HttpStatus.CREATED);
    }

    // 2. Input Manual
    @PostMapping
    public ResponseEntity<Schedule> createSchedule(@RequestBody Schedule schedule) {
        return new ResponseEntity<>(scheduleService.createManualSchedule(schedule), HttpStatus.CREATED);
    }

    // 3. Ambil Semua To-Do & Schedule per Workspace
    @GetMapping("/workspace/{workspaceId}")
    public ResponseEntity<List<Schedule>> getSchedulesByWorkspace(@PathVariable Long workspaceId) {
        return ResponseEntity.ok(scheduleService.getSchedulesByWorkspace(workspaceId));
    }

    // 4. Toggle Checklist Selesai / Belum
    @PatchMapping("/{id}/toggle-complete")
    public ResponseEntity<Schedule> toggleComplete(@PathVariable Long id) {
        return ResponseEntity.ok(scheduleService.toggleComplete(id));
    }

    // 5. Update To-Do / Schedule
    @PutMapping("/{id}")
    public ResponseEntity<Schedule> updateSchedule(
            @PathVariable Long id,
            @RequestBody Schedule updatedData) {
        return ResponseEntity.ok(scheduleService.updateSchedule(id, updatedData));
    }

    // 6. Delete To-Do / Schedule
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSchedule(@PathVariable Long id) {
        scheduleService.deleteSchedule(id);
        return ResponseEntity.noContent().build();
    }

    // 7. Assign Task khusus ADMIN
    @PatchMapping("/{id}/assign")
    public ResponseEntity<Schedule> assignTask(
            @PathVariable Long id,
            @RequestParam Long adminUserId,
            @RequestParam Long targetUserId) {
        return ResponseEntity.ok(scheduleService.assignTask(id, adminUserId, targetUserId));
    }
}