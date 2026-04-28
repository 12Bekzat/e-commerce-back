package com.ecommerce.ecommerce.dto;

import jakarta.validation.constraints.Pattern;

public record AdminUpdateRoleRequest(
        @Pattern(regexp = "ROLE_ADMIN|ROLE_ANALYST") String role
) {
}
