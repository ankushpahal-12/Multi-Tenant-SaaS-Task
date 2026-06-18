package com.example.usertenant.dto;

public class LoginResponseDto {
    private String token;
    private String email;
    private String fullName;
    private String role;
    private Long tenantId;
    private String tenantName;

    public LoginResponseDto() {}

    public LoginResponseDto(String token, String email, String fullName, String role, Long tenantId, String tenantName) {
        this.token = token;
        this.email = email;
        this.fullName = fullName;
        this.role = role;
        this.tenantId = tenantId;
        this.tenantName = tenantName;
    }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public Long getTenantId() { return tenantId; }
    public void setTenantId(Long tenantId) { this.tenantId = tenantId; }

    public String getTenantName() { return tenantName; }
    public void setTenantName(String tenantName) { this.tenantName = tenantName; }
}
