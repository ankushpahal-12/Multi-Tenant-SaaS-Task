package com.example.notificationaudit.repository;

import com.example.notificationaudit.model.NotificationLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface NotificationLogRepository extends JpaRepository<NotificationLog, Long> {
    List<NotificationLog> findByTenantId(Long tenantId);
}
