package com.lira.report;

public record ActivityDto(
        String user,
        String message,
        String time,
        String type
) {}
