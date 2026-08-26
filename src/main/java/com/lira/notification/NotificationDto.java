package com.lira.notification;

public record NotificationDto(
        Long id,
        String icon,
        String tone,
        String title,
        String message,
        String time,
        boolean read
) {}
