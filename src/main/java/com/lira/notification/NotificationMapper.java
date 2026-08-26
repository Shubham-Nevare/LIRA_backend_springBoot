package com.lira.notification;

import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.OffsetDateTime;

@Component
public class NotificationMapper {

    public NotificationDto toDto(Notification n) {
        return new NotificationDto(
                n.getId(),
                n.getIcon(),
                n.getTone(),
                n.getTitle(),
                n.getMessage(),
                humanizeAgo(n.getCreatedAt()),
                n.getReadAt() != null
        );
    }

    private String humanizeAgo(OffsetDateTime createdAt) {
        Duration diff = Duration.between(createdAt, OffsetDateTime.now());
        long minutes = diff.toMinutes();
        if (minutes < 1) return "just now";
        if (minutes < 60) return minutes + " min ago";
        long hours = diff.toHours();
        if (hours < 24) return hours + " hr ago";
        long days = diff.toDays();
        return days + " day" + (days == 1 ? "" : "s") + " ago";
    }
}
