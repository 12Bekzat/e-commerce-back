package com.ecommerce.ecommerce.dto;

import java.math.BigDecimal;
import java.util.List;

public record AdminSummaryResponse(
        long users,
        long products,
        long recommendations,
        long pendingRecommendations,
        long approvedRecommendations,
        long overriddenRecommendations,
        BigDecimal catalogValue,
        double averageDemand,
        List<String> systemNotes
) {
}
