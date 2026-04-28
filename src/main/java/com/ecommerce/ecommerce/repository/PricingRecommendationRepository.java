package com.ecommerce.ecommerce.repository;

import com.ecommerce.ecommerce.domain.PricingRecommendation;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PricingRecommendationRepository extends JpaRepository<PricingRecommendation, Long> {
    @EntityGraph(attributePaths = "product")
    Optional<PricingRecommendation> findByProductSku(String sku);
}
