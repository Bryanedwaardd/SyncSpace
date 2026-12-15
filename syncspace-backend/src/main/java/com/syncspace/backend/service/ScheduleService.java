package com.syncspace.backend.service;

import com.syncspace.backend.entity.Schedule;
import com.syncspace.backend.entity.User;
import com.syncspace.backend.entity.Workspace;
import com.syncspace.backend.enums.TaskType;
import com.syncspace.backend.repository.ScheduleRepository;
import com.syncspace.backend.repository.UserRepository;
import com.syncspace.backend.repository.WorkspaceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

@Service
public class ScheduleService {

    private final ScheduleRepository scheduleRepository;
    private final WorkspaceRepository workspaceRepository;
    private final UserRepository userRepository;
    private final MlClientService mlClientService;

    public ScheduleService(ScheduleRepository scheduleRepository,
                           WorkspaceRepository workspaceRepository,
                           UserRepository userRepository,
                           MlClientService mlClientService){
        this.scheduleRepository = scheduleRepository;
        this.workspaceRepository = workspaceRepository;
        this.userRepository = userRepository;
        this.mlClientService = mlClientService;
    }

    @Transactional
    public Schedule parseAndSaveSchedule(Long workspaceId, Long userId, Long assignedToId, String rawText){
        //1. panggil fastapi dengan method parseText() yang sudah ada (Map<String, Object>)

        Map<String, Object> mlResult = mlClientService.parseText(rawText);

        Workspace workspace = workspaceRepository.findById(workspaceId)
                .orElseThrow(()-> new RuntimeException("Workspace tidak ditemukan"));
        User creator = userRepository.findById(userId)
                .orElseThrow(()-> new RuntimeException("User tidak ditemukan"));
        User assignee = (assignedToId != null)
                ? userRepository.findById(assignedToId).orElse(creator)
                : creator;

        //2. Ambil field dari Map hasil ML
        String type = mlResult.get("type") != null ? mlResult.get("type").toString() : "todo";
        String title = mlResult.get("title") != null ? mlResult.get("title").toString() : rawText;
        String dueDate = mlResult.get("due_date") != null ? mlResult.get("due_date").toString() : null;
        String dueTime = mlResult.get("due_time") != null ? mlResult.get("due_time").toString() : null;
        String startTime = mlResult.get("start_time") != null ? mlResult.get("start_time").toString() : null;
        String endTime = mlResult.get("end_time") != null ? mlResult.get("end_time").toString() : null;

        Schedule schedule = new Schedule();
        schedule.setWorkspace(workspace);
        schedule.setCreatedBy(creator);
        schedule.setAssignedTo(assignee);
        schedule.setTitle(title);

        boolean isTodo = "todo".equalsIgnoreCase(type);
        schedule.setTaskType(isTodo ? TaskType.TODO_LIST : TaskType.CALENDAR_EVENT);

        if (dueDate != null && !dueDate.isEmpty()) {
            schedule.setTargetDate(LocalDate.parse(dueDate));
        }

        if (isTodo) {
            if (dueTime != null && !dueTime.isEmpty()) {
                schedule.setStartTime(LocalTime.parse(dueTime));
            }
        } else {
            String start = (startTime != null && !startTime.isEmpty()) ? startTime : dueTime;
            if (start != null && !start.isEmpty()) {
                schedule.setStartTime(LocalTime.parse(start));
            }
            if (endTime != null && !endTime.isEmpty()) {
                schedule.setEndTime(LocalTime.parse(endTime));
            }
        }

        schedule.setIsCompleted(false);
        return scheduleRepository.save(schedule);
    }

    public Schedule createManualSchedule(Schedule schedule) {
        return scheduleRepository.save(schedule);
    }

    public List<Schedule> getSchedulesByWorkspace(Long workspaceId) {
        return scheduleRepository.findByWorkspaceId(workspaceId);
    }

    public Schedule toggleComplete(Long scheduleId) {
        Schedule schedule = scheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new RuntimeException("Item tidak ditemukan"));
        schedule.setIsCompleted(!Boolean.TRUE.equals(schedule.getIsCompleted()));
        return scheduleRepository.save(schedule);
    }
}
