package com.example.taskworkflow.client;

import com.example.taskworkflow.dto.AuditLogDto;
import com.example.taskworkflow.dto.NotificationLogDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class NotificationAuditClient {

    private final RestTemplate restTemplate;
    private final String baseUrl;

    public NotificationAuditClient(
            @Value("${services.notification-audit.url}") String baseUrl) {
        this.restTemplate = new RestTemplate();
        this.baseUrl = baseUrl;
    }

    public void logAudit(String action, Long tenantId, String userEmail, String details) {
        String url = baseUrl + "/api/audits";
        try {
            AuditLogDto dto = new AuditLogDto(action, tenantId, userEmail, details);
            restTemplate.postForObject(url, dto, Void.class);
        } catch (Exception e) {
            System.err.println("Failed to log audit to " + url + ": " + e.getMessage());
        }
    }

    public void logNotification(String recipient, Long tenantId, String message, String type) {
        String url = baseUrl + "/api/notifications";
        try {
            NotificationLogDto dto = new NotificationLogDto(recipient, tenantId, message, type);
            restTemplate.postForObject(url, dto, Void.class);
        } catch (Exception e) {
            System.err.println("Failed to dispatch notification to " + url + ": " + e.getMessage());
        }
    }
}
