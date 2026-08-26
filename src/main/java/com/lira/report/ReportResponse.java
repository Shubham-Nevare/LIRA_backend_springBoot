package com.lira.report;

import java.util.List;

public record ReportResponse(
        ReportStats stats,
        List<TeamPerformanceDto> teamPerformance,
        List<ActivityDto> activities
) {}
