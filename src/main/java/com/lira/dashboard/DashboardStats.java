package com.lira.dashboard;

public record DashboardStats(
        long totalProjects,
        long activeProjects,
        long totalTasks,
        long completedTasks,
        long inProgress,
        long overdue,
        int readiness,
        int completionRate
) {}
