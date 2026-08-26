package com.lira.project;

import com.lira.project.dto.ProjectDto;
import com.lira.task.TaskRepository;
import org.springframework.stereotype.Component;

@Component
public class ProjectMapper {

    private final TaskRepository taskRepository;

    public ProjectMapper(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    public ProjectDto toDto(Project project) {
        long taskCount = taskRepository.countByProject_Id(project.getId());
        return new ProjectDto(
                project.getId(),
                project.getName(),
                project.getCode(),
                project.getDescription(),
                project.getStatus(),
                project.getProgress(),
                project.getOwner() != null ? project.getOwner().getName() : null,
                project.getDueDate(),
                taskCount,
                project.getManager() != null ? project.getManager().getName() : null
        );
    }
}
