package com.example.taskworkflow.dto;

public class UserClaimsDto {
    private String email;
    private String role;
    private Long tenantId;
    private String tenantName;
    private boolean valid;

    public UserClaimsDto() {}

    public UserClaimsDto(String email, String role, Long tenantId, String tenantName, boolean valid) {
        this.email = email;
        this.role = role;
        this.tenantId = tenantId;
        this.tenantName = tenantName;
        this.valid = valid;
    }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public Long getTenantId() { return tenantId; }
    public void setTenantId(Long tenantId) { this.tenantId = tenantId; }

    public String getTenantName() { return tenantName; }
    public void setTenantName(String tenantName) { this.tenantName = tenantName; }

    public boolean isValid() { return valid; }
    public void setValid(boolean valid) { this.valid = valid; }
}
