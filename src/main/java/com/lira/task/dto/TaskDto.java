package com.lira.task.dto;

import java.time.LocalDate;
import java.time.OffsetDateTime;

public record TaskDto(
        Long id,
        String title,
        String description,
        String status,
        String priority,
        String developer,
        Long developerId,
        LocalDate startDate,
        LocalDate dueDate,
        OffsetDateTime updatedAt,
        Long projectId
) {}
