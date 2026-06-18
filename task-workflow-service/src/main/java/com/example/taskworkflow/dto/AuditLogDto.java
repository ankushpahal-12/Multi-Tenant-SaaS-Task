package com.example.taskworkflow.dto;

public class AuditLogDto {
    private String action;
    private Long tenantId;
    private String userEmail;
    private String details;

    public AuditLogDto() {}

    public AuditLogDto(String action, Long tenantId, String userEmail, String details) {
        this.action = action;
        this.tenantId = tenantId;
        this.userEmail = userEmail;
        this.details = details;
    }

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    public Long getTenantId() { return tenantId; }
    public void setTenantId(Long tenantId) { this.tenantId = tenantId; }

    public String getUserEmail() { return userEmail; }
    public void setUserEmail(String userEmail) { this.userEmail = userEmail; }

    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }
}
