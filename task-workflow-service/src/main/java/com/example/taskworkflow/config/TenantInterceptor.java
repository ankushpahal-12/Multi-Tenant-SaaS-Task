package com.example.taskworkflow.config;

import com.example.taskworkflow.client.UserTenantClient;
import com.example.taskworkflow.dto.UserClaimsDto;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class TenantInterceptor implements HandlerInterceptor {

    private final UserTenantClient userTenantClient;

    public TenantInterceptor(UserTenantClient userTenantClient) {
        this.userTenantClient = userTenantClient;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // Allow OPTIONS preflight requests without validation
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
            response.setContentType("application/json");
            response.getWriter().write("{\"error\": \"Missing or invalid Authorization header\"}");
            response.getWriter().flush();
            return false;
        }

        String token = authHeader.substring(7);
        UserClaimsDto claims = userTenantClient.validateToken(token);

        if (claims == null || !claims.isValid()) {
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
            response.setContentType("application/json");
            response.getWriter().write("{\"error\": \"Invalid or expired JWT token\"}");
            response.getWriter().flush();
            return false;
        }

        TenantContext.setCurrentTenant(claims.getTenantId());
        TenantContext.setCurrentUserEmail(claims.getEmail());
        TenantContext.setCurrentUserRole(claims.getRole());

        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        TenantContext.clear();
    }
}
