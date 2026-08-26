package com.lira.project.dto;

import java.time.LocalDate;

public record ProjectDto(
        Long id,
        String name,
        String code,
        String description,
        String status,
        Integer progress,
        String owner,
        LocalDate dueDate,
        Long tasks,
        String manager
) {}
