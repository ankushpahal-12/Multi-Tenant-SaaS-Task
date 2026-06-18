package com.example.usertenant.service;

import com.example.usertenant.dto.TenantRegistrationDto;
import com.example.usertenant.model.Tenant;
import com.example.usertenant.repository.TenantRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TenantService {
    private final TenantRepository tenantRepository;

    public TenantService(TenantRepository tenantRepository) {
        this.tenantRepository = tenantRepository;
    }

    @Transactional
    public Tenant registerTenant(TenantRegistrationDto dto) {
        if (tenantRepository.findByName(dto.getName()).isPresent()) {
            throw new IllegalArgumentException("Tenant with name '" + dto.getName() + "' already exists");
        }
        if (tenantRepository.findByDomain(dto.getDomain()).isPresent()) {
            throw new IllegalArgumentException("Tenant with domain '" + dto.getDomain() + "' already exists");
        }
        Tenant tenant = new Tenant(dto.getName(), dto.getDomain());
        return tenantRepository.save(tenant);
    }

    public List<Tenant> getAllTenants() {
        return tenantRepository.findAll();
    }

    public Tenant getTenantById(Long id) {
        return tenantRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Tenant not found with ID: " + id));
    }
}
