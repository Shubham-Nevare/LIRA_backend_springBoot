package com.lira.report;

import com.lira.project.Project;
import com.lira.project.ProjectRepository;
import com.lira.task.Task;
import com.lira.task.TaskRepository;
import com.lira.user.AppUser;
import com.lira.user.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ReportService {

    private final ProjectRepository projectRepository;
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    public ReportService(ProjectRepository projectRepository, TaskRepository taskRepository, UserRepository userRepository) {
        this.projectRepository = projectRepository;
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
    }

    public ReportResponse build(Long projectId, String teamId, LocalDate startDate, LocalDate endDate) {
        List<Task> tasks = projectId != null
                ? taskRepository.findByProject_Id(projectId)
                : taskRepository.findAll();

        if (startDate != null) {
            tasks = tasks.stream().filter(t -> t.getDueDate() == null || !t.getDueDate().isBefore(startDate)).toList();
        }
        if (endDate != null) {
            tasks = tasks.stream().filter(t -> t.getDueDate() == null || !t.getDueDate().isAfter(endDate)).toList();
        }

        long total = tasks.size();
        long completed = tasks.stream().filter(t -> "Done".equals(t.getStatus())).count();
        long pending = total - completed;
        LocalDate today = LocalDate.now();
        long criticalBugs = tasks.stream()
                .filter(t -> "High".equals(t.getPriority()) && !"Done".equals(t.getStatus()))
                .count();

        LocalDate releaseDate = projectId != null
                ? projectRepository.findById(projectId).map(Project::getDueDate).orElse(null)
                : null;
        long daysRemaining = releaseDate != null
                ? Math.max(0, java.time.temporal.ChronoUnit.DAYS.between(today, releaseDate))
                : 0;

        int readiness = total == 0 ? 0 : (int) Math.round((completed * 100.0) / total);

        ReportStats stats = new ReportStats(readiness, total, completed, pending, criticalBugs, releaseDate, daysRemaining);

        Map<AppUser, List<Task>> byDeveloper = tasks.stream()
                .filter(t -> t.getDeveloper() != null)
                .collect(Collectors.groupingBy(Task::getDeveloper));

        List<TeamPerformanceDto> teamPerformance = byDeveloper.entrySet().stream()
                .map(e -> {
                    AppUser dev = e.getKey();
                    long assigned = e.getValue().size();
                    long done = e.getValue().stream().filter(t -> "Done".equals(t.getStatus())).count();
                    String status = dev.getPerformance() != null && dev.getPerformance() > 90 ? "Excellent"
                            : dev.getPerformance() != null && dev.getPerformance() > 75 ? "Good" : "Average";
                    return new TeamPerformanceDto(dev.getName(), done, assigned - done, 0,
                            dev.getPerformance(), status);
                })
                .toList();

        List<ActivityDto> activities = tasks.stream()
                .sorted((a, b) -> b.getUpdatedAt().compareTo(a.getUpdatedAt()))
                .limit(20)
                .map(t -> new ActivityDto(
                        t.getDeveloper() == null ? "System" : t.getDeveloper().getName(),
                        t.getTitle(),
                        t.getUpdatedAt().toString(),
                        "Done".equals(t.getStatus()) ? "success" : "In Progress".equals(t.getStatus()) ? "primary" : "warning"))
                .toList();

        return new ReportResponse(stats, teamPerformance, activities);
    }
}
