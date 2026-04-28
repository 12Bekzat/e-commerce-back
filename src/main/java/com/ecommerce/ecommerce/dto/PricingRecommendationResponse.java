package com.ecommerce.ecommerce.dto;

import com.ecommerce.ecommerce.domain.PricingRecommendation;
import java.math.BigDecimal;

public record PricingRecommendationResponse(
        String sku,
        String product,
        BigDecimal currentPrice,
        BigDecimal recommendedPrice,
        double elasticity,
        int confidence,
        String status
) {
    public static PricingRecommendationResponse from(PricingRecommendation recommendation) {
        return new PricingRecommendationResponse(
                recommendation.getProduct().getSku(),
                recommendation.getProduct().getName(),
                recommendation.getCurrentPrice(),
                recommendation.getRecommendedPrice(),
                recommendation.getElasticity(),
                recommendation.getConfidence(),
                formatStatus(recommendation.getStatus().name())
        );
    }

    private static String formatStatus(String status) {
        return status.charAt(0) + status.substring(1).toLowerCase();
    }
}
