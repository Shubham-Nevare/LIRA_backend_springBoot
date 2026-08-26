package com.lira.report;

public record TeamPerformanceDto(
        String name,
        long completed,
        long pending,
        long bugs,
        Double efficiency,
        String status
) {}
