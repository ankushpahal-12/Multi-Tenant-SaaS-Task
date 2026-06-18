package com.example.notificationaudit.controller;

import com.example.notificationaudit.model.NotificationLog;
import com.example.notificationaudit.service.NotificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin
@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @PostMapping
    public ResponseEntity<NotificationLog> logNotification(@RequestBody NotificationLog log) {
        return ResponseEntity.ok(notificationService.logNotification(log));
    }

    @GetMapping
    public ResponseEntity<List<NotificationLog>> getNotifications(@RequestParam Long tenantId) {
        return ResponseEntity.ok(notificationService.getNotificationsByTenant(tenantId));
    }
}
