package com.edustack.server1.security;

public record AuthUser(String userId, String email, String name, String imageUrl, String role) {
}
