package com.example.notificationaudit.controller;

import com.example.notificationaudit.model.AuditLog;
import com.example.notificationaudit.service.AuditService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin
@RestController
@RequestMapping("/api/audits")
public class AuditController {
    private final AuditService auditService;

    public AuditController(AuditService auditService) {
        this.auditService = auditService;
    }

    @PostMapping
    public ResponseEntity<AuditLog> logAudit(@RequestBody AuditLog log) {
        return ResponseEntity.ok(auditService.logAudit(log));
    }

    @GetMapping
    public ResponseEntity<List<AuditLog>> getAudits(@RequestParam Long tenantId) {
        return ResponseEntity.ok(auditService.getAuditLogsByTenant(tenantId));
    }
}
