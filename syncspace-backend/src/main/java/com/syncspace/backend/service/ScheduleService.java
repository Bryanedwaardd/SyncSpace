package com.syncspace.backend.service;

import com.syncspace.backend.entity.Schedule;
import com.syncspace.backend.entity.User;
import com.syncspace.backend.entity.Workspace;
import com.syncspace.backend.entity.WorkspaceMember;
import com.syncspace.backend.enums.TaskType;
import com.syncspace.backend.repository.ScheduleRepository;
import com.syncspace.backend.repository.UserRepository;
import com.syncspace.backend.repository.WorkspaceMemberRepository;
import com.syncspace.backend.repository.WorkspaceRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

@Service
public class ScheduleService {

    private final ScheduleRepository scheduleRepository;
    private final WorkspaceRepository workspaceRepository;
    private final UserRepository userRepository;
    private final WorkspaceMemberRepository workspaceMemberRepository;
    private final MlClientService mlClientService;

    public ScheduleService(ScheduleRepository scheduleRepository,
                           WorkspaceRepository workspaceRepository,
                           UserRepository userRepository,
                           WorkspaceMemberRepository workspaceMemberRepository,
                           MlClientService mlClientService) {
        this.scheduleRepository = scheduleRepository;
        this.workspaceRepository = workspaceRepository;
        this.userRepository = userRepository;
        this.workspaceMemberRepository = workspaceMemberRepository;
        this.mlClientService = mlClientService;
    }

    // 1. Input manual (To-Do / Calendar Event)
    @Transactional
    public Schedule createSchedule(Schedule schedule) {
        if (schedule.getTaskType() == TaskType.CALENDAR_EVENT) {
            checkScheduleConflict(schedule);
        }
        return scheduleRepository.save(schedule);
    }

    // 2. Ambil daftar jadwal per workspace (dengan filter opsional ?type=)
    public List<Schedule> getSchedulesByWorkspace(Long workspaceId, TaskType type) {
        if (type != null) {
            return scheduleRepository.findByWorkspaceIdAndTaskType(workspaceId, type);
        }
        return scheduleRepository.findByWorkspaceId(workspaceId);
    }

    // 3. Edit jadwal / tugas
    @Transactional
    public Schedule updateSchedule(Long id, Schedule updated) {
        Schedule existing = scheduleRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Schedule tidak ditemukan dengan ID: " + id));

        if (updated.getTitle() != null) existing.setTitle(updated.getTitle());
        if (updated.getTaskType() != null) existing.setTaskType(updated.getTaskType());
        if (updated.getTargetDate() != null) existing.setTargetDate(updated.getTargetDate());
        if (updated.getStartTime() != null) existing.setStartTime(updated.getStartTime());
        if (updated.getEndTime() != null) existing.setEndTime(updated.getEndTime());
        if (updated.getIsCompleted() != null) existing.setIsCompleted(updated.getIsCompleted());
        if (updated.getAssignedTo() != null) existing.setAssignedTo(updated.getAssignedTo());

        if (existing.getTaskType() == TaskType.CALENDAR_EVENT) {
            checkScheduleConflict(existing);
        }

        return scheduleRepository.save(existing);
    }

    // 4. Hapus jadwal / tugas
    @Transactional
    public void deleteSchedule(Long id) {
        if (!scheduleRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Schedule tidak ditemukan dengan ID: " + id);
        }
        scheduleRepository.deleteById(id);
    }

    // 5. Toggle checklist selesai/belum
    @Transactional
    public Schedule toggleComplete(Long id) {
        Schedule schedule = scheduleRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Schedule tidak ditemukan dengan ID: " + id));
        boolean current = Boolean.TRUE.equals(schedule.getIsCompleted());
        schedule.setIsCompleted(!current);
        return scheduleRepository.save(schedule);
    }

    // 6. Assign task ke member (khusus ADMIN workspace)
    @Transactional
    public Schedule assignTask(Long scheduleId, Long adminUserId, Long targetUserId) {
        Schedule schedule = scheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Schedule tidak ditemukan dengan ID: " + scheduleId));

        Long workspaceId = schedule.getWorkspace().getId();
        WorkspaceMember requester = workspaceMemberRepository
                .findByWorkspaceIdAndUserId(workspaceId, adminUserId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN,
                        "User bukan anggota workspace ini"));

        if (!"ADMIN".equalsIgnoreCase(String.valueOf(requester.getRole()))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Hanya ADMIN yang dapat menugaskan task");
        }

        User targetUser = userRepository.findById(targetUserId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "User tujuan tidak ditemukan dengan ID: " + targetUserId));

        schedule.setAssignedTo(targetUser);
        return scheduleRepository.save(schedule);
    }

    // 7. Parse teks via FastAPI (MlClientService) & simpan ke database
    @SuppressWarnings("unchecked")
    @Transactional
    public Schedule parseAndSaveSchedule(Long workspaceId, Long userId, Long assignedToId, String rawText) {
        Workspace workspace = workspaceRepository.findById(workspaceId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Workspace tidak ditemukan dengan ID: " + workspaceId));
        User createdBy = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "User tidak ditemukan dengan ID: " + userId));

        User assignedTo = createdBy;
        if (assignedToId != null) {
            assignedTo = userRepository.findById(assignedToId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                            "Assigned user tidak ditemukan dengan ID: " + assignedToId));
        }

        // Panggil ML Service (FastAPI)
        Map<String, Object> mlResult = mlClientService.parseText(rawText);

        Schedule schedule = new Schedule();
        schedule.setWorkspace(workspace);
        schedule.setCreatedBy(createdBy);
        schedule.setAssignedTo(assignedTo);
        schedule.setTitle(rawText); // fallback jika ML tidak mengirim title
        schedule.setTaskType(TaskType.TODO_LIST);
        schedule.setIsCompleted(false);

        // Baca nested object "event" dari hasil FastAPI
        Map<String, Object> eventMap = (Map<String, Object>) mlResult.get("event");
        if (eventMap != null) {
            if (eventMap.get("title") != null) {
                schedule.setTitle(eventMap.get("title").toString());
            }
            if (eventMap.get("date") != null) {
                schedule.setTargetDate(LocalDate.parse(eventMap.get("date").toString()));
            }
            if (eventMap.get("start_time") != null) {
                schedule.setStartTime(LocalTime.parse(eventMap.get("start_time").toString()));
            }
            if (eventMap.get("end_time") != null) {
                schedule.setEndTime(LocalTime.parse(eventMap.get("end_time").toString()));
            }
        }

        if (schedule.getTaskType() == TaskType.CALENDAR_EVENT) {
            checkScheduleConflict(schedule);
        }

        return scheduleRepository.save(schedule);
    }

    // 8. Helper: User-Centric Conflict Detection (status 409 Conflict)
    private void checkScheduleConflict(Schedule newSchedule) {
        if (newSchedule.getAssignedTo() == null
                || newSchedule.getTargetDate() == null
                || newSchedule.getStartTime() == null
                || newSchedule.getEndTime() == null) {
            return;
        }

        Long userId = newSchedule.getAssignedTo().getId();
        List<Schedule> existingEvents = scheduleRepository
                .findByAssignedToIdAndTargetDateAndTaskType(userId, newSchedule.getTargetDate(), TaskType.CALENDAR_EVENT);

        for (Schedule event : existingEvents) {
            if (newSchedule.getId() != null && newSchedule.getId().equals(event.getId())) {
                continue;
            }
            if (event.getStartTime() == null || event.getEndTime() == null) {
                continue;
            }

            boolean isOverlap = newSchedule.getStartTime().isBefore(event.getEndTime())
                    && newSchedule.getEndTime().isAfter(event.getStartTime());

            if (isOverlap) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Jadwal bentrok dengan '" + event.getTitle() + "' ("
                                + event.getStartTime() + " - " + event.getEndTime() + ")"
                );
            }
        }
    }
}