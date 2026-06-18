package com.example.usertenant.service;

import com.example.usertenant.config.JwtTokenProvider;
import com.example.usertenant.dto.LoginRequestDto;
import com.example.usertenant.dto.LoginResponseDto;
import com.example.usertenant.dto.UserRegistrationDto;
import com.example.usertenant.model.Tenant;
import com.example.usertenant.model.User;
import com.example.usertenant.model.UserRole;
import com.example.usertenant.repository.TenantRepository;
import com.example.usertenant.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final TenantRepository tenantRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    public UserService(UserRepository userRepository, 
                       TenantRepository tenantRepository, 
                       PasswordEncoder passwordEncoder, 
                       JwtTokenProvider jwtTokenProvider) {
        this.userRepository = userRepository;
        this.tenantRepository = tenantRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @Transactional
    public User registerUser(UserRegistrationDto dto) {
        if (userRepository.findByEmail(dto.getEmail()).isPresent()) {
            throw new IllegalArgumentException("User with email '" + dto.getEmail() + "' already exists");
        }

        Tenant tenant = tenantRepository.findById(dto.getTenantId())
                .orElseThrow(() -> new IllegalArgumentException("Tenant not found with ID: " + dto.getTenantId()));

        UserRole role;
        try {
            role = UserRole.valueOf(dto.getRole().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid role. Role must be ADMIN, MANAGER, or MEMBER");
        }

        String passwordHash = passwordEncoder.encode(dto.getPassword());
        User user = new User(dto.getEmail(), passwordHash, dto.getFullName(), role, tenant);
        return userRepository.save(user);
    }

    public LoginResponseDto login(LoginRequestDto dto) {
        User user = userRepository.findByEmail(dto.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));

        if (!passwordEncoder.matches(dto.getPassword(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid email or password");
        }

        Tenant tenant = user.getTenant();
        String token = jwtTokenProvider.generateToken(user.getEmail(), user.getRole().name(), tenant.getId(), tenant.getName());

        return new LoginResponseDto(
                token,
                user.getEmail(),
                user.getFullName(),
                user.getRole().name(),
                tenant.getId(),
                tenant.getName()
        );
    }

    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found with email: " + email));
    }
}
