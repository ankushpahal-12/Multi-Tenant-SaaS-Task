package com.example.taskworkflow.dto;

public class NotificationLogDto {
    private String recipient;
    private Long tenantId;
    private String message;
    private String type;

    public NotificationLogDto() {}

    public NotificationLogDto(String recipient, Long tenantId, String message, String type) {
        this.recipient = recipient;
        this.tenantId = tenantId;
        this.message = message;
        this.type = type;
    }

    public String getRecipient() { return recipient; }
    public void setRecipient(String recipient) { this.recipient = recipient; }

    public Long getTenantId() { return tenantId; }
    public void setTenantId(Long tenantId) { this.tenantId = tenantId; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
}
