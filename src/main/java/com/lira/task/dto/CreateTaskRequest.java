package com.lira.task.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDate;

public record CreateTaskRequest(
        @NotBlank String title,
        String description,
        @Pattern(regexp = "To Do|In Progress|MR Review|Done") String status,
        @Pattern(regexp = "High|Medium|Low") String priority,
        Long developerId,
        LocalDate startDate,
        LocalDate dueDate,
        @NotNull Long projectId
) {}
