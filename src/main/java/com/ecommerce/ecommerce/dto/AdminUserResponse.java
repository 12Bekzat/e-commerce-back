package com.ecommerce.ecommerce.dto;

import com.ecommerce.ecommerce.domain.AppUser;
import java.time.Instant;

public record AdminUserResponse(Long id, String name, String email, String role, Instant createdAt) {
    public static AdminUserResponse from(AppUser user) {
        return new AdminUserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.getCreatedAt()
        );
    }
}
