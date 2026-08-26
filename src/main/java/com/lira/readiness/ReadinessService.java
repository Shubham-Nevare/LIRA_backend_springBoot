package com.lira.readiness;

import com.lira.task.TaskRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class ReadinessService {

    private final TaskRepository taskRepository;

    public ReadinessService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    public ReadinessResponse build(Long projectId) {
        long total = taskRepository.countAll(projectId);
        long completed = taskRepository.countByStatusAndProject("Done", projectId);
        long inReview = taskRepository.countByStatusAndProject("MR Review", projectId);
        long inProgress = taskRepository.countByStatusAndProject("In Progress", projectId);
        long overdue = taskRepository.countOverdue(LocalDate.now(), projectId);

        int readiness = total == 0 ? 0 : (int) Math.round((completed * 100.0) / total);

        List<HealthMetricDto> metrics = List.of(
                new HealthMetricDto("ri-checkbox-circle-line", String.valueOf(completed), "Completed Tasks", "success"),
                new HealthMetricDto("ri-loop-right-line", String.valueOf(inProgress), "In Progress", "info"),
                new HealthMetricDto("ri-git-pull-request-line", String.valueOf(inReview), "In MR Review", "warning"),
                new HealthMetricDto("ri-alarm-warning-line", String.valueOf(overdue), "Overdue Tasks", overdue > 0 ? "danger" : "success")
        );

        return new ReadinessResponse(readiness, metrics);
    }
}
