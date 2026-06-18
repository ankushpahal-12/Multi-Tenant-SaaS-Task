package com.example.notificationaudit.service;

import com.example.notificationaudit.model.AuditLog;
import com.example.notificationaudit.repository.AuditLogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AuditService {
    private final AuditLogRepository auditLogRepository;

    public AuditService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Transactional
    public AuditLog logAudit(AuditLog log) {
        return auditLogRepository.save(log);
    }

    public List<AuditLog> getAuditLogsByTenant(Long tenantId) {
        return auditLogRepository.findByTenantId(tenantId);
    }
}
