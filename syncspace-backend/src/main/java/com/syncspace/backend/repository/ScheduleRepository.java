package com.syncspace.backend.repository;

import com.syncspace.backend.entity.Schedule;
import com.syncspace.backend.enums.TaskType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ScheduleRepository extends JpaRepository<Schedule, Long> {
    List<Schedule> findByWorkspaceId(Long workspaceId);
    List<Schedule> findByWorkspaceIdAndTaskType(Long workspaceId, TaskType taskType);

    List<Schedule> findByAssignedToIdAndTargetDateAndTaskType(
            Long assignedToId,
            LocalDate targetDate,
            TaskType taskType
    );
}