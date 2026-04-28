package com.ecommerce.ecommerce.dto;

import java.util.List;

public record AnalyticsResponse(
        List<MetricResponse> marketSignals,
        List<MetricResponse> diagnostics,
        List<ChartPointResponse> demandByHour,
        List<RegionResponse> regionalPerformance,
        List<String> activityFeed
) {
}
