package com.lira.project.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDate;

public record UpdateProjectRequest(
        String name,
        String description,
        @Pattern(regexp = "In Progress|Completed|Delayed") String status,
        @Min(0) @Max(100) Integer progress,
        Long ownerId,
        Long managerId,
        LocalDate dueDate
) {}
