package com.lira.task;

import com.lira.task.dto.TaskDto;
import org.springframework.stereotype.Component;

@Component
public class TaskMapper {

    public TaskDto toDto(Task task) {
        return new TaskDto(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getPriority(),
                task.getDeveloper() != null ? task.getDeveloper().getName() : null,
                task.getDeveloper() != null ? task.getDeveloper().getId() : null,
                task.getStartDate(),
                task.getDueDate(),
                task.getUpdatedAt(),
                task.getProject().getId()
        );
    }
}
