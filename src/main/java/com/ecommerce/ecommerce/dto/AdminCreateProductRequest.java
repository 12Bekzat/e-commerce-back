package com.ecommerce.ecommerce.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;

public record AdminCreateProductRequest(
        @NotBlank String sku,
        @NotBlank String name,
        @NotBlank String category,
        @DecimalMin("0.01") BigDecimal price,
        @Min(0) int stock,
        @Min(0) double rating,
        @Min(0) int reviews,
        @Min(0) @Max(100) int demandIndex,
        @NotBlank String image,
        @NotBlank String description
) {
}
