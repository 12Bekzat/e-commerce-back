package com.ecommerce.ecommerce.auth;

public record JwtPrincipal(Long userId, String email, String role) {
}
