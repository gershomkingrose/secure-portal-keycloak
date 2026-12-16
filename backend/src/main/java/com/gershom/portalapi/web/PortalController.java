package com.gershom.portalapi.web;

import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class PortalController {

    @GetMapping("/public/hello")
    public Map<String, String> hello() {
        return Map.of("message", "Hello! This endpoint is public.");
    }

    @GetMapping("/me")
    public Map<String, Object> me(JwtAuthenticationToken auth) {
        Jwt jwt = auth.getToken();
        List<String> roles = auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toList();
        return Map.of(
                "username", auth.getName(),
                "email", Objects.requireNonNullElse(jwt.getClaimAsString("email"), ""),
                "roles", roles);
    }

    @GetMapping("/admin/stats")
    public Map<String, Object> adminStats() {
        return Map.of("activeUsers", 42, "message", "Only admins can see this.");
    }
}
