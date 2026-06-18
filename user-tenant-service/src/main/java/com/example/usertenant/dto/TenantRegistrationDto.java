package com.example.usertenant.dto;

import jakarta.validation.constraints.NotBlank;

public class TenantRegistrationDto {
    @NotBlank(message = "Tenant name is required")
    private String name;

    @NotBlank(message = "Tenant domain is required")
    private String domain;

    public TenantRegistrationDto() {}

    public TenantRegistrationDto(String name, String domain) {
        this.name = name;
        this.domain = domain;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDomain() { return domain; }
    public void setDomain(String domain) { this.domain = domain; }
}
