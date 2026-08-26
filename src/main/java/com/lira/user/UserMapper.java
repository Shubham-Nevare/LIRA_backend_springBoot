package com.lira.user;

import com.lira.project.ProjectMemberRepository;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class UserMapper {

    private final ProjectMemberRepository projectMemberRepository;

    public UserMapper(ProjectMemberRepository projectMemberRepository) {
        this.projectMemberRepository = projectMemberRepository;
    }

    public UserDto toDto(AppUser user) {
        List<Long> projectIds = projectMemberRepository.findProjectIdsByUserId(user.getId());
        return new UserDto(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getPhone(),
                user.getDepartment(),
                user.getRole(),
                user.getStatus(),
                user.getPerformance(),
                user.getAvatarUrl(),
                user.getJoinedDate(),
                projectIds
        );
    }
}
