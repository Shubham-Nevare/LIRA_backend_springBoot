package com.lira.report;

import java.time.LocalDate;

public record ReportStats(
        int readiness,
        long totalTasks,
        long completed,
        long pending,
        long criticalBugs,
        LocalDate releaseDate,
        long daysRemaining
) {}
