package com.ecommerce.ecommerce.service;

import com.ecommerce.ecommerce.dto.AnalyticsResponse;
import com.ecommerce.ecommerce.dto.ChartPointResponse;
import com.ecommerce.ecommerce.dto.MetricResponse;
import com.ecommerce.ecommerce.dto.RegionResponse;
import com.ecommerce.ecommerce.repository.PricingRecommendationRepository;
import com.ecommerce.ecommerce.repository.ProductRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AnalyticsService {
    private final ProductRepository products;
    private final PricingRecommendationRepository recommendations;

    public AnalyticsService(ProductRepository products, PricingRecommendationRepository recommendations) {
        this.products = products;
        this.recommendations = recommendations;
    }

    @Transactional(readOnly = true)
    public AnalyticsResponse summary() {
        var productList = products.findAll();
        var recommendationList = recommendations.findAll();
        var averageDemand = productList.stream()
                .mapToInt(product -> product.getDemandIndex())
                .average()
                .orElse(0);
        var approvedCount = recommendationList.stream()
                .filter(item -> "APPROVED".equals(item.getStatus().name()))
                .count();

        return new AnalyticsResponse(
                List.of(
                        new MetricResponse("Revenue uplift (7d)", "+" + Math.round(averageDemand / 10.0) + ".4%", "up"),
                        new MetricResponse("Elasticity drift", "-0.12", "neutral"),
                        new MetricResponse("Stockout risk", productList.stream().anyMatch(item -> item.getStock() < 25) ? "Medium" : "Low", "up"),
                        new MetricResponse("Approved prices", String.valueOf(approvedCount), "up")
                ),
                List.of(
                        new MetricResponse("MAPE", "92%", "up"),
                        new MetricResponse("Data freshness", "87%", "up"),
                        new MetricResponse("RL reward stability", "84%", "neutral")
                ),
                List.of(
                        new ChartPointResponse("08:00", 46),
                        new ChartPointResponse("10:00", 62),
                        new ChartPointResponse("12:00", 91),
                        new ChartPointResponse("14:00", 74),
                        new ChartPointResponse("16:00", 88),
                        new ChartPointResponse("18:00", 67)
                ),
                List.of(
                        new RegionResponse("Almaty", 6.2, 92),
                        new RegionResponse("Astana", 4.4, 85),
                        new RegionResponse("Shymkent", 2.8, 73),
                        new RegionResponse("Karaganda", 1.9, 64)
                ),
                List.of(
                        "RL model retrained on recent demand events.",
                        "Price floor constraint applied to premium SKUs.",
                        "Demand forecast variance normalized after campaign data refresh.",
                        "Manual overrides are logged for audit and feedback learning."
                )
        );
    }
}
