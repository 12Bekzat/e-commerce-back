package com.ecommerce.ecommerce.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.math.BigDecimal;

public record AdminUpdateProductRequest(
        @DecimalMin("0.01") BigDecimal price,
        @Min(0) Integer stock,
        @Min(0) @Max(100) Integer demandIndex
) {
}
