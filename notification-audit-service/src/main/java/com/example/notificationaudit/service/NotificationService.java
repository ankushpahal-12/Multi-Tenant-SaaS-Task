package com.example.notificationaudit.service;

import com.example.notificationaudit.model.NotificationLog;
import com.example.notificationaudit.repository.NotificationLogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NotificationService {
    private final NotificationLogRepository notificationLogRepository;

    public NotificationService(NotificationLogRepository notificationLogRepository) {
        this.notificationLogRepository = notificationLogRepository;
    }

    @Transactional
    public NotificationLog logNotification(NotificationLog log) {
        // Mock Dispatch logging to standard out
        System.out.println("DISPATCHING NOTIFICATION: [" + log.getType() + "] To: " + log.getRecipient() + " - Msg: " + log.getMessage());
        return notificationLogRepository.save(log);
    }

    public List<NotificationLog> getNotificationsByTenant(Long tenantId) {
        return notificationLogRepository.findByTenantId(tenantId);
    }
}
