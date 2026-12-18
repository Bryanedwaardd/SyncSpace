package com.syncspace.backend.controller;

import com.syncspace.backend.entity.Schedule;
import com.syncspace.backend.enums.TaskType;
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

    // 1. Input manual (To-Do / Calendar Event)
    @PostMapping
    public ResponseEntity<Schedule> createSchedule(@RequestBody Schedule schedule) {
        Schedule saved = scheduleService.createSchedule(schedule);
        return new ResponseEntity<>(saved, HttpStatus.CREATED);
    }

    // 2. Ambil daftar jadwal per workspace (filter opsional: ?type=TODO_LIST atau ?type=CALENDAR_EVENT)
    @GetMapping("/workspace/{workspaceId}")
    public ResponseEntity<List<Schedule>> getSchedulesByWorkspace(
            @PathVariable Long workspaceId,
            @RequestParam(required = false) TaskType type) {
        return ResponseEntity.ok(scheduleService.getSchedulesByWorkspace(workspaceId, type));
    }

    // 3. Input teks chat -> ML FastAPI (/parse)
    @PostMapping("/parse-text")
    public ResponseEntity<Schedule> parseText(
            @RequestParam Long workspaceId,
            @RequestParam Long userId,
            @RequestParam(required = false) Long assignedTo,
            @RequestBody String rawText) {
        Schedule saved = scheduleService.parseAndSaveSchedule(workspaceId, userId, assignedTo, rawText);
        return new ResponseEntity<>(saved, HttpStatus.CREATED);
    }

    // 4. Edit jadwal / tugas
    @PutMapping("/{id}")
    public ResponseEntity<Schedule> updateSchedule(
            @PathVariable Long id,
            @RequestBody Schedule updatedSchedule) {
        return ResponseEntity.ok(scheduleService.updateSchedule(id, updatedSchedule));
    }

    // 5. Hapus jadwal / tugas
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSchedule(@PathVariable Long id) {
        scheduleService.deleteSchedule(id);
        return ResponseEntity.noContent().build();
    }

    // 6. Toggle checklist selesai/belum
    @PatchMapping("/{id}/toggle-complete")
    public ResponseEntity<Schedule> toggleComplete(@PathVariable Long id) {
        return ResponseEntity.ok(scheduleService.toggleComplete(id));
    }

    // 7. Assign task ke member (khusus ADMIN workspace)
    @PatchMapping("/{id}/assign")
    public ResponseEntity<Schedule> assignTask(
            @PathVariable Long id,
            @RequestParam Long adminUserId,
            @RequestParam Long targetUserId) {
        return ResponseEntity.ok(scheduleService.assignTask(id, adminUserId, targetUserId));
    }
}