package com.ecommerce.ecommerce.repository;

import com.ecommerce.ecommerce.domain.AppUser;
import com.ecommerce.ecommerce.domain.DecisionLog;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DecisionLogRepository extends JpaRepository<DecisionLog, Long> {
    @EntityGraph(attributePaths = {"recommendation", "recommendation.product"})
    List<DecisionLog> findTop8ByUserOrderByCreatedAtDesc(AppUser user);
}
