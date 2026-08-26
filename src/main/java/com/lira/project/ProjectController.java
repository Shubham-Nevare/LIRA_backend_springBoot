package com.lira.project;

import com.lira.project.dto.*;
import com.lira.common.security.CurrentUser;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ProjectController {

    private final ProjectService projectService;
    private final CurrentUser currentUser;

    public ProjectController(ProjectService projectService, CurrentUser currentUser) {
        this.projectService = projectService;
        this.currentUser = currentUser;
    }

    @GetMapping("/projects")
    public List<ProjectDto> list(@RequestParam(required = false) String status,
                                  @RequestParam(required = false) Long ownerId,
                                  @RequestParam(required = false) Integer page,
                                  @RequestParam(required = false) Integer size) {
        return projectService.list(status, ownerId, page, size, currentUser.id());
    }

    @GetMapping("/projects/{id}")
    public ProjectDto getById(@PathVariable Long id) {
        return projectService.getById(id);
    }

    @PostMapping("/projects")
    @PreAuthorize("hasRole('PROJECT_MANAGER')")
    @ResponseStatus(HttpStatus.CREATED)
    public ProjectDto create(@Valid @RequestBody CreateProjectRequest request) {
        return projectService.create(request);
    }

    @PatchMapping("/projects/{id}")
    @PreAuthorize("hasRole('PROJECT_MANAGER')")
    public ProjectDto update(@PathVariable Long id, @Valid @RequestBody UpdateProjectRequest request) {
        return projectService.update(id, request);
    }

    @DeleteMapping("/projects/{id}")
    @PreAuthorize("hasRole('PROJECT_MANAGER')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        projectService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/projects/{projectId}/members/{userId}")
    @PreAuthorize("hasRole('PROJECT_MANAGER')")
    public ResponseEntity<Void> removeMember(@PathVariable Long projectId, @PathVariable Long userId) {
        projectService.removeMember(projectId, userId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/projects/{projectId}/members/{userId}")
    @PreAuthorize("hasRole('PROJECT_MANAGER')")
    public ResponseEntity<Void> addMember(@PathVariable Long projectId, @PathVariable Long userId) {
        projectService.addMember(projectId, userId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/projects/{projectId}/invitations")
    @PreAuthorize("hasRole('PROJECT_MANAGER')")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> invite(@PathVariable Long projectId, @Valid @RequestBody InvitationRequest request) {
        ProjectInvitation invitation = projectService.invite(projectId, request);
        return Map.of(
                "id", invitation.getId(),
                "email", invitation.getEmail(),
                "role", invitation.getRole(),
                "department", invitation.getDepartment() == null ? "" : invitation.getDepartment(),
                "status", invitation.getStatus(),
                "projectId", projectId
        );
    }
}
