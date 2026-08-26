package com.lira.task;

import com.lira.common.exception.ApiException;
import com.lira.project.Project;
import com.lira.project.ProjectRepository;
import com.lira.task.dto.CreateTaskRequest;
import com.lira.task.dto.TaskDto;
import com.lira.task.dto.UpdateTaskRequest;
import com.lira.user.AppUser;
import com.lira.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final com.lira.project.ProjectMemberRepository projectMemberRepository;
    private final TaskMapper taskMapper;

    public TaskService(TaskRepository taskRepository,
                        ProjectRepository projectRepository,
                        UserRepository userRepository,
                        com.lira.project.ProjectMemberRepository projectMemberRepository,
                        TaskMapper taskMapper) {
        this.taskRepository = taskRepository;
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
        this.projectMemberRepository = projectMemberRepository;
        this.taskMapper = taskMapper;
    }

    public Task getEntity(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Task not found: " + id));
    }

    public TaskDto getById(Long id) {
        return taskMapper.toDto(getEntity(id));
    }

    public List<TaskDto> search(Long projectId, Long developerId, String status) {
        return taskRepository.search(projectId, developerId, status).stream()
                .map(taskMapper::toDto)
                .toList();
    }

    @Transactional
    public TaskDto create(CreateTaskRequest request) {
        Project project = projectRepository.findById(request.projectId())
                .orElseThrow(() -> ApiException.notFound("Project not found: " + request.projectId()));

        AppUser developer = null;
        if (request.developerId() != null) {
            developer = userRepository.findById(request.developerId())
                    .orElseThrow(() -> ApiException.notFound("Developer not found: " + request.developerId()));
            if (!projectMemberRepository.existsByProject_IdAndUser_Id(project.getId(), developer.getId())) {
                throw ApiException.unprocessable("Developer does not belong to this project");
            }
        }
        validateDates(request.startDate() != null ? request.startDate() : null,
                request.dueDate());

        Task task = new Task();
        task.setProject(project);
        task.setDeveloper(developer);
        task.setTitle(request.title());
        task.setDescription(request.description() != null ? request.description() : "");
        task.setStatus(request.status() != null ? request.status() : "To Do");
        task.setPriority(request.priority() != null ? request.priority() : "Medium");
        task.setStartDate(request.startDate());
        task.setDueDate(request.dueDate());

        return taskMapper.toDto(taskRepository.save(task));
    }

    @Transactional
    public TaskDto update(Long id, UpdateTaskRequest request) {
        Task task = getEntity(id);

        if (request.title() != null && !request.title().isBlank()) task.setTitle(request.title());
        if (request.description() != null) task.setDescription(request.description());
        if (request.status() != null) task.setStatus(request.status());
        if (request.priority() != null) task.setPriority(request.priority());
        if (request.startDate() != null) task.setStartDate(request.startDate());
        if (request.dueDate() != null) task.setDueDate(request.dueDate());

        if (request.developerId() != null) {
            AppUser developer = userRepository.findById(request.developerId())
                    .orElseThrow(() -> ApiException.notFound("Developer not found: " + request.developerId()));
            if (!projectMemberRepository.existsByProject_IdAndUser_Id(task.getProject().getId(), developer.getId())) {
                throw ApiException.unprocessable("Developer does not belong to this project");
            }
            task.setDeveloper(developer);
        }

        validateDates(task.getStartDate(), task.getDueDate());

        return taskMapper.toDto(taskRepository.save(task));
    }

    @Transactional
    public void delete(Long id) {
        Task task = getEntity(id);
        taskRepository.delete(task);
    }

    private void validateDates(java.time.LocalDate start, java.time.LocalDate due) {
        if (start != null && due != null && due.isBefore(start)) {
            throw ApiException.unprocessable("dueDate cannot be before startDate");
        }
    }
}
