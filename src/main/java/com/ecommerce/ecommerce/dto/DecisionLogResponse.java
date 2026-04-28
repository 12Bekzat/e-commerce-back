package com.ecommerce.ecommerce.dto;

import com.ecommerce.ecommerce.domain.DecisionLog;
import java.math.BigDecimal;
import java.time.Instant;

public record DecisionLogResponse(
        String id,
        Instant createdAt,
        String status,
        String product,
        BigDecimal price,
        String impact
) {
    public static DecisionLogResponse from(DecisionLog log) {
        var recommendation = log.getRecommendation();
        var delta = log.getPrice().subtract(recommendation.getCurrentPrice());
        var impact = (delta.signum() >= 0 ? "+" : "") + delta.stripTrailingZeros().toPlainString() + " price delta";
        return new DecisionLogResponse(
                "DEC-" + String.format("%04d", log.getId()),
                log.getCreatedAt(),
                formatStatus(log.getStatus().name()),
                recommendation.getProduct().getName(),
                log.getPrice(),
                impact
        );
    }

    private static String formatStatus(String status) {
        return status.charAt(0) + status.substring(1).toLowerCase();
    }
}
