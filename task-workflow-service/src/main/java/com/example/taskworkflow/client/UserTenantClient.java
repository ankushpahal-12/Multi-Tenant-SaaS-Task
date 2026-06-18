package com.example.taskworkflow.client;

import com.example.taskworkflow.dto.UserClaimsDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

@Component
public class UserTenantClient {

    private final RestTemplate restTemplate;
    private final String baseUrl;

    public UserTenantClient(
            @Value("${services.user-tenant.url}") String baseUrl) {
        this.restTemplate = new RestTemplate();
        this.baseUrl = baseUrl;
    }

    public UserClaimsDto validateToken(String token) {
        String url = UriComponentsBuilder.fromHttpUrl(baseUrl)
                .path("/api/auth/validate")
                .queryParam("token", token)
                .toUriString();
        try {
            return restTemplate.getForObject(url, UserClaimsDto.class);
        } catch (Exception e) {
            return new UserClaimsDto(null, null, null, null, false);
        }
    }
}
