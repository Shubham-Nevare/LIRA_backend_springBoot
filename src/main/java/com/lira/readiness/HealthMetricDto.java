package com.lira.readiness;

public record HealthMetricDto(
        String icon,
        String value,
        String label,
        String tone
) {}
