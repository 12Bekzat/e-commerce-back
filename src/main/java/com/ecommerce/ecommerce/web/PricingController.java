package com.ecommerce.ecommerce.web;

import com.ecommerce.ecommerce.auth.JwtPrincipal;
import com.ecommerce.ecommerce.dto.OverridePriceRequest;
import com.ecommerce.ecommerce.dto.PricingRecommendationResponse;
import com.ecommerce.ecommerce.service.PricingService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pricing")
public class PricingController {
    private final PricingService pricingService;

    public PricingController(PricingService pricingService) {
        this.pricingService = pricingService;
    }

    @GetMapping("/recommendations")
    public List<PricingRecommendationResponse> recommendations() {
        return pricingService.allRecommendations();
    }

    @PostMapping("/approve-all")
    public List<PricingRecommendationResponse> approveAll(@AuthenticationPrincipal JwtPrincipal principal) {
        return pricingService.approveAll(principal.userId());
    }

    @PostMapping("/{sku}/approve")
    public PricingRecommendationResponse approveOne(
            @AuthenticationPrincipal JwtPrincipal principal,
            @PathVariable String sku
    ) {
        return pricingService.approveOne(principal.userId(), sku);
    }

    @PatchMapping("/{sku}/override")
    public PricingRecommendationResponse override(
            @AuthenticationPrincipal JwtPrincipal principal,
            @PathVariable String sku,
            @Valid @RequestBody OverridePriceRequest request
    ) {
        return pricingService.override(principal.userId(), sku, request);
    }

    @PostMapping("/recalculate")
    public List<PricingRecommendationResponse> recalculate() {
        return pricingService.recalculate();
    }
}
