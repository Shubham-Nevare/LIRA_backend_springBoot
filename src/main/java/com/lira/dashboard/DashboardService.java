package com.lira.dashboard;

import com.lira.notification.NotificationRepository;
import com.lira.notification.NotificationMapper;
import com.lira.project.Project;
import com.lira.project.ProjectMapper;
import com.lira.project.ProjectRepository;
import com.lira.task.TaskRepository;
import com.lira.user.AppUser;
import com.lira.user.UserMapper;
import com.lira.user.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class DashboardService {

    private final ProjectRepository projectRepository;
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final NotificationRepository notificationRepository;
    private final ProjectMapper projectMapper;
    private final UserMapper userMapper;
    private final NotificationMapper notificationMapper;

    public DashboardService(ProjectRepository projectRepository,
                             TaskRepository taskRepository,
                             UserRepository userRepository,
                             NotificationRepository notificationRepository,
                             ProjectMapper projectMapper,
                             UserMapper userMapper,
                             NotificationMapper notificationMapper) {
        this.projectRepository = projectRepository;
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
        this.notificationRepository = notificationRepository;
        this.projectMapper = projectMapper;
        this.userMapper = userMapper;
        this.notificationMapper = notificationMapper;
    }

    public DashboardResponse build(Long projectId, Long currentUserId) {
        List<Project> projects = projectId != null
                ? projectRepository.findById(projectId)
                    .filter(project -> projectMemberExists(project.getId(), currentUserId))
                    .map(List::of).orElse(List.of())
                : projectRepository.findByMemberUserId(currentUserId);

        long totalProjects = projects.size();
        long activeProjects = projects.stream().filter(p -> "In Progress".equals(p.getStatus())).count();

        long totalTasks = taskRepository.countAll(projectId);
        long completedTasks = taskRepository.countByStatusAndProject("Done", projectId);
        long inProgressTasks = taskRepository.countByStatusAndProject("In Progress", projectId);
        long overdue = taskRepository.countOverdue(LocalDate.now(), projectId);

        int completionRate = totalTasks == 0 ? 0 : (int) Math.round((completedTasks * 100.0) / totalTasks);
        int readiness = projects.isEmpty() ? 0 :
                (int) Math.round(projects.stream().mapToInt(Project::getProgress).average().orElse(0));

        DashboardStats stats = new DashboardStats(
                totalProjects, activeProjects, totalTasks, completedTasks,
                inProgressTasks, overdue, readiness, completionRate
        );

        List<AppUser> team = projectId != null
                ? userRepository.findByProjectId(projectId)
                : userRepository.findByProjectIds(projects.stream().map(Project::getId).toList());

        return new DashboardResponse(
                stats,
                projects.stream().map(projectMapper::toDto).toList(),
                team.stream().map(userMapper::toDto).toList(),
                notificationRepository.findByUser_IdOrderByCreatedAtDesc(currentUserId).stream()
                        .map(notificationMapper::toDto)
                        .toList()
        );
    }

        private boolean projectMemberExists(Long projectId, Long userId) {
                return projectRepository.findByMemberUserId(userId).stream().anyMatch(project -> project.getId().equals(projectId));
        }
}
