package com.lira.notification;

import com.lira.common.security.CurrentUser;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;
    private final CurrentUser currentUser;

    public NotificationController(NotificationService notificationService, CurrentUser currentUser) {
        this.notificationService = notificationService;
        this.currentUser = currentUser;
    }

    @GetMapping
    public List<NotificationDto> list() {
        return notificationService.listForUser(currentUser.id());
    }

    @PatchMapping("/{id}/read")
    public NotificationDto markRead(@PathVariable Long id) {
        return notificationService.markRead(id, currentUser.id());
    }

    @PostMapping("/read-all")
    public Map<String, Boolean> markAllRead() {
        notificationService.markAllRead(currentUser.id());
        return Map.of("success", true);
    }
}
