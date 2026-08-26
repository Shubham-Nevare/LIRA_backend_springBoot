package com.lira.task.dto;

import jakarta.validation.constraints.Pattern;

import java.time.LocalDate;

public record UpdateTaskRequest(
        String title,
        String description,
        @Pattern(regexp = "To Do|In Progress|MR Review|Done") String status,
        @Pattern(regexp = "High|Medium|Low") String priority,
        Long developerId,
        LocalDate startDate,
        LocalDate dueDate
) {}
