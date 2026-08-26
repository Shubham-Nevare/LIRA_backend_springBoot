package com.lira.project;

import com.lira.common.exception.ApiException;
import com.lira.project.dto.CreateProjectRequest;
import com.lira.project.dto.InvitationRequest;
import com.lira.project.dto.ProjectDto;
import com.lira.project.dto.UpdateProjectRequest;
import com.lira.user.AppUser;
import com.lira.user.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final ProjectInvitationRepository invitationRepository;
    private final UserRepository userRepository;
    private final ProjectMapper projectMapper;

    public ProjectService(ProjectRepository projectRepository,
                           ProjectMemberRepository projectMemberRepository,
                           ProjectInvitationRepository invitationRepository,
                           UserRepository userRepository,
                           ProjectMapper projectMapper) {
        this.projectRepository = projectRepository;
        this.projectMemberRepository = projectMemberRepository;
        this.invitationRepository = invitationRepository;
        this.userRepository = userRepository;
        this.projectMapper = projectMapper;
    }

    public Project getEntity(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Project not found: " + id));
    }

    public List<ProjectDto> list(String status, Long ownerId, Integer page, Integer size, Long currentUserId) {
        Pageable pageable = PageRequest.of(page != null ? page : 0, size != null ? size : 50);
        Page<Project> result = projectRepository.searchForMember(currentUserId, status, ownerId, pageable);
        return result.getContent().stream().map(projectMapper::toDto).toList();
    }

    public ProjectDto getById(Long id) {
        return projectMapper.toDto(getEntity(id));
    }

    @Transactional
    public ProjectDto create(CreateProjectRequest request) {
        if (projectRepository.existsByCode(request.code())) {
            throw ApiException.conflict("Project code already exists: " + request.code());
        }
        Project project = new Project();
        project.setName(request.name());
        project.setCode(request.code());
        project.setDescription(request.description() != null ? request.description() : "");
        project.setStatus(request.status() != null ? request.status() : "In Progress");
        project.setProgress(request.progress() != null ? request.progress() : 0);
        project.setDueDate(request.dueDate());
        if (request.ownerId() != null) project.setOwner(findUser(request.ownerId()));
        if (request.managerId() != null) project.setManager(findUser(request.managerId()));
        Project saved = projectRepository.save(project);

        if (saved.getOwner() != null) {
            addMemberInternal(saved, saved.getOwner());
        }
        return projectMapper.toDto(saved);
    }

    @Transactional
    public ProjectDto update(Long id, UpdateProjectRequest request) {
        Project project = getEntity(id);
        if (request.name() != null && !request.name().isBlank()) project.setName(request.name());
        if (request.description() != null) project.setDescription(request.description());
        if (request.status() != null) project.setStatus(request.status());
        if (request.progress() != null) project.setProgress(request.progress());
        if (request.dueDate() != null) project.setDueDate(request.dueDate());
        if (request.ownerId() != null) project.setOwner(findUser(request.ownerId()));
        if (request.managerId() != null) project.setManager(findUser(request.managerId()));
        return projectMapper.toDto(projectRepository.save(project));
    }

    @Transactional
    public void delete(Long id) {
        Project project = getEntity(id);
        projectRepository.delete(project);
    }

    @Transactional
    public void removeMember(Long projectId, Long userId) {
        Project project = getEntity(projectId);
        AppUser user = findUser(userId);
        var member = projectMemberRepository.findByProject_IdAndUser_Id(project.getId(), user.getId())
                .orElseThrow(() -> ApiException.notFound("User is not a member of this project"));
        projectMemberRepository.delete(member);
    }

    @Transactional
    public void addMember(Long projectId, Long userId) {
        Project project = getEntity(projectId);
        AppUser user = findUser(userId);
        addMemberInternal(project, user);
    }

    @Transactional
    public ProjectInvitation invite(Long projectId, InvitationRequest request) {
        Project project = getEntity(projectId);
        ProjectInvitation invitation = new ProjectInvitation();
        invitation.setProject(project);
        invitation.setEmail(request.email());
        invitation.setRole(request.role());
        invitation.setDepartment(request.department());
        invitation.setStatus("Pending");
        return invitationRepository.save(invitation);
    }

    private void addMemberInternal(Project project, AppUser user) {
        if (!projectMemberRepository.existsByProject_IdAndUser_Id(project.getId(), user.getId())) {
            ProjectMember member = new ProjectMember();
            member.setProject(project);
            member.setUser(user);
            projectMemberRepository.save(member);
        }
    }

    private AppUser findUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("User not found: " + id));
    }
}
