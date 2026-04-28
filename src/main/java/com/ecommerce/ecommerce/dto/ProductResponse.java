package com.ecommerce.ecommerce.dto;

import com.ecommerce.ecommerce.domain.Product;
import java.math.BigDecimal;

public record ProductResponse(
        Long id,
        String sku,
        String name,
        String category,
        BigDecimal price,
        int stock,
        double rating,
        int reviews,
        int demandIndex,
        String image,
        String description
) {
    public static ProductResponse from(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getSku(),
                product.getName(),
                product.getCategory(),
                product.getPrice(),
                product.getStock(),
                product.getRating(),
                product.getReviews(),
                product.getDemandIndex(),
                product.getImage(),
                product.getDescription()
        );
    }
}
