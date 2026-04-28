package com.ecommerce.ecommerce.service;

import com.ecommerce.ecommerce.domain.AppUser;
import com.ecommerce.ecommerce.domain.DecisionLog;
import com.ecommerce.ecommerce.domain.PricingRecommendation;
import com.ecommerce.ecommerce.domain.RecommendationStatus;
import com.ecommerce.ecommerce.dto.DecisionLogResponse;
import com.ecommerce.ecommerce.dto.OverridePriceRequest;
import com.ecommerce.ecommerce.dto.PricingRecommendationResponse;
import com.ecommerce.ecommerce.repository.DecisionLogRepository;
import com.ecommerce.ecommerce.repository.PricingRecommendationRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;
import java.util.Random;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PricingService {
    private final PricingRecommendationRepository recommendations;
    private final DecisionLogRepository decisionLogs;
    private final AuthService authService;
    private final Random random = new Random(42);

    public PricingService(
            PricingRecommendationRepository recommendations,
            DecisionLogRepository decisionLogs,
            AuthService authService
    ) {
        this.recommendations = recommendations;
        this.decisionLogs = decisionLogs;
        this.authService = authService;
    }

    @Transactional(readOnly = true)
    public List<PricingRecommendationResponse> allRecommendations() {
        return recommendations.findAll().stream()
                .sorted(Comparator.comparing(item -> item.getProduct().getSku()))
                .map(PricingRecommendationResponse::from)
                .toList();
    }

    @Transactional
    public List<PricingRecommendationResponse> approveAll(Long userId) {
        var user = authService.findUser(userId);
        recommendations.findAll().forEach(recommendation -> approve(user, recommendation));
        return allRecommendations();
    }

    @Transactional
    public PricingRecommendationResponse approveOne(Long userId, String sku) {
        var recommendation = findBySku(sku);
        approve(authService.findUser(userId), recommendation);
        return PricingRecommendationResponse.from(recommendation);
    }

    @Transactional
    public PricingRecommendationResponse override(Long userId, String sku, OverridePriceRequest request) {
        var recommendation = findBySku(sku);
        recommendation.setRecommendedPrice(request.price().setScale(2, RoundingMode.HALF_UP));
        recommendation.setStatus(RecommendationStatus.OVERRIDDEN);
        log(authService.findUser(userId), recommendation);
        return PricingRecommendationResponse.from(recommendation);
    }

    @Transactional
    public List<PricingRecommendationResponse> recalculate() {
        recommendations.findAll().forEach(recommendation -> {
            var factor = BigDecimal.valueOf(0.97 + random.nextDouble() * 0.06);
            var nextPrice = recommendation.getRecommendedPrice()
                    .multiply(factor)
                    .setScale(0, RoundingMode.HALF_UP)
                    .max(BigDecimal.TEN)
                    .setScale(2, RoundingMode.HALF_UP);
            recommendation.setRecommendedPrice(nextPrice);
            recommendation.setConfidence(Math.min(99, Math.max(80, recommendation.getConfidence() + random.nextInt(5) - 2)));
            recommendation.setStatus(RecommendationStatus.RECALCULATED);
        });
        return allRecommendations();
    }

    @Transactional(readOnly = true)
    public List<DecisionLogResponse> decisionHistory(Long userId) {
        AppUser user = authService.findUser(userId);
        return decisionLogs.findTop8ByUserOrderByCreatedAtDesc(user).stream()
                .map(DecisionLogResponse::from)
                .toList();
    }

    private PricingRecommendation findBySku(String sku) {
        return recommendations.findByProductSku(sku)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Recommendation not found."));
    }

    private void approve(AppUser user, PricingRecommendation recommendation) {
        recommendation.setStatus(RecommendationStatus.APPROVED);
        log(user, recommendation);
    }

    private void log(AppUser user, PricingRecommendation recommendation) {
        decisionLogs.save(new DecisionLog(
                user,
                recommendation,
                recommendation.getStatus(),
                recommendation.getRecommendedPrice()
        ));
    }
}
