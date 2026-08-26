package com.lira.readiness;

import java.util.List;

public record ReadinessResponse(
        int readiness,
        List<HealthMetricDto> healthMetrics
) {}
