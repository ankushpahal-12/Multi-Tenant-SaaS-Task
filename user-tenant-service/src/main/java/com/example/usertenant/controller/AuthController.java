package com.example.usertenant.controller;

import com.example.usertenant.config.JwtTokenProvider;
import com.example.usertenant.dto.LoginRequestDto;
import com.example.usertenant.dto.LoginResponseDto;
import com.example.usertenant.dto.UserClaimsDto;
import com.example.usertenant.dto.UserRegistrationDto;
import com.example.usertenant.model.User;
import com.example.usertenant.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@CrossOrigin
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final UserService userService;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthController(UserService userService, JwtTokenProvider jwtTokenProvider) {
        this.userService = userService;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @PostMapping("/register")
    public ResponseEntity<User> registerUser(@Valid @RequestBody UserRegistrationDto dto) {
        return ResponseEntity.ok(userService.registerUser(dto));
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> login(@Valid @RequestBody LoginRequestDto dto) {
        return ResponseEntity.ok(userService.login(dto));
    }

    @GetMapping("/validate")
    public ResponseEntity<UserClaimsDto> validateToken(@RequestParam String token) {
        try {
            if (jwtTokenProvider.validateToken(token)) {
                var claims = jwtTokenProvider.getClaimsFromToken(token);
                return ResponseEntity.ok(new UserClaimsDto(
                        claims.getSubject(),
                        claims.get("role", String.class),
                        claims.get("tenantId", Long.class),
                        claims.get("tenantName", String.class),
                        true
                ));
            }
        } catch (Exception e) {
            // Log parse errors if needed
        }
        return ResponseEntity.ok(new UserClaimsDto(null, null, null, null, false));
    }
}
