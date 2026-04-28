package com.ecommerce.ecommerce.web;

import com.ecommerce.ecommerce.auth.JwtPrincipal;
import com.ecommerce.ecommerce.dto.DecisionLogResponse;
import com.ecommerce.ecommerce.service.PricingService;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/profile")
public class ProfileController {
    private final PricingService pricingService;

    public ProfileController(PricingService pricingService) {
        this.pricingService = pricingService;
    }

    @GetMapping("/decisions")
    public List<DecisionLogResponse> decisions(@AuthenticationPrincipal JwtPrincipal principal) {
        return pricingService.decisionHistory(principal.userId());
    }
}
