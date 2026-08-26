package com.lira.user;

import com.lira.common.exception.ApiException;
import com.lira.project.Project;
import com.lira.project.ProjectMember;
import com.lira.project.ProjectMemberRepository;
import com.lira.project.ProjectRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository projectMemberRepository;

    public UserService(UserRepository userRepository, UserMapper userMapper, PasswordEncoder passwordEncoder,
                       ProjectRepository projectRepository, ProjectMemberRepository projectMemberRepository) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.projectRepository = projectRepository;
        this.projectMemberRepository = projectMemberRepository;
    }

    public AppUser getEntity(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("User not found: " + id));
    }

    public UserDto getById(Long id) {
        return userMapper.toDto(getEntity(id));
    }

    public List<UserDto> listAll(Long projectId) {
        List<AppUser> users = projectId != null
                ? userRepository.findByProjectId(projectId)
                : userRepository.findAll();
        return users.stream().map(userMapper::toDto).toList();
    }

    @Transactional
    public UserDto updateProfile(Long id, UpdateProfileRequest request) {
        AppUser user = getEntity(id);
        if (request.name() != null && !request.name().isBlank()) user.setName(request.name());
        if (request.email() != null && !request.email().isBlank()) {
            if (!request.email().equalsIgnoreCase(user.getEmail()) && userRepository.existsByEmail(request.email())) {
                throw ApiException.conflict("Email already in use");
            }
            user.setEmail(request.email());
        }
        if (request.phone() != null) user.setPhone(request.phone());
        if (request.department() != null && !request.department().isBlank()) user.setDepartment(request.department());
        return userMapper.toDto(userRepository.save(user));
    }

    @Transactional
    public UserDto create(CreateUserRequest request, Long projectId) {
        if (userRepository.existsByEmployeeId(request.employeeId())) {
            throw ApiException.conflict("Employee ID already exists");
        }
        if (userRepository.existsByEmail(request.email())) {
            throw ApiException.conflict("Email already exists");
        }
        AppUser user = new AppUser();
        user.setEmployeeId(request.employeeId());
        user.setName(request.name());
        user.setEmail(request.email());
        user.setPhone(request.phone());
        user.setDepartment(request.department());
        user.setRole(request.role());
        user.setStatus("Active");
        user.setPerformance(0.0);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        AppUser saved = userRepository.save(user);
        if (projectId != null) {
            Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> ApiException.notFound("Project not found: " + projectId));
            ProjectMember member = new ProjectMember();
            member.setProject(project);
            member.setUser(saved);
            projectMemberRepository.save(member);
        }
        return userMapper.toDto(saved);
    }

    @Transactional
    public UserDto adminUpdate(Long id, UpdateProfileRequest request) {
        return updateProfile(id, request);
    }
}
