package com.edustack.server1.security;

import com.edustack.server1.config.AppProperties;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {
    private final ObjectMapper objectMapper;
    private final AppProperties properties;

    public AuthService(ObjectMapper objectMapper, AppProperties properties) {
        this.objectMapper = objectMapper;
        this.properties = properties;
    }

    public AuthUser currentUser(HttpServletRequest request) {
        Map<String, Object> claims = jwtClaims(request);
        String userId = stringClaim(claims, "sub");
        if (userId == null || userId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Unauthorized");
        }

        String email = firstNonBlank(
                stringClaim(claims, "email"),
                stringClaim(claims, "primary_email_address")
        );
        String name = firstNonBlank(stringClaim(claims, "name"), "User");
        String imageUrl = firstNonBlank(stringClaim(claims, "picture"), "");
        String role = roleClaim(claims);

        return new AuthUser(userId, email, name, imageUrl, role);
    }

    public AuthUser requireEducator(HttpServletRequest request) {
        AuthUser user = currentUser(request);
        if (!"educator".equals(user.role())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Unauthorized Access");
        }
        return user;
    }

    public AuthUser requireAdmin(HttpServletRequest request) {
        AuthUser user = currentUser(request);
        String adminEmail = properties.getAdminEmail() == null ? "" : properties.getAdminEmail().trim();
        if (user.email() == null || adminEmail.isBlank() || !adminEmail.equalsIgnoreCase(user.email().trim())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Unauthorized");
        }
        return user;
    }

    private Map<String, Object> jwtClaims(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Unauthorized");
        }
        String token = header.substring("Bearer ".length());
        String[] parts = token.split("\\.");
        if (parts.length < 2) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid token");
        }
        try {
            byte[] payload = Base64.getUrlDecoder().decode(parts[1]);
            return objectMapper.readValue(new String(payload, StandardCharsets.UTF_8), new TypeReference<>() {});
        } catch (Exception error) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid token");
        }
    }

    @SuppressWarnings("unchecked")
    private String roleClaim(Map<String, Object> claims) {
        Object metadata = claims.get("public_metadata");
        if (metadata instanceof Map<?, ?> map) {
            Object role = map.get("role");
            if (role != null) return role.toString();
        }
        Object role = claims.get("role");
        return role == null ? "student" : role.toString();
    }

    private String stringClaim(Map<String, Object> claims, String key) {
        Object value = claims.get(key);
        return value == null ? null : value.toString();
    }

    private String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) return value;
        }
        return "";
    }
}
