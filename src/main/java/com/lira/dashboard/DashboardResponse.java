package com.lira.dashboard;

import com.lira.notification.NotificationDto;
import com.lira.project.dto.ProjectDto;
import com.lira.user.UserDto;

import java.util.List;

public record DashboardResponse(
        DashboardStats stats,
        List<ProjectDto> projects,
        List<UserDto> team,
        List<NotificationDto> notifications
) {}
