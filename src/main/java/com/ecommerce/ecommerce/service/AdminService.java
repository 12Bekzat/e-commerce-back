package com.ecommerce.ecommerce.service;

import com.ecommerce.ecommerce.domain.RecommendationStatus;
import com.ecommerce.ecommerce.domain.Product;
import com.ecommerce.ecommerce.dto.AdminCreateProductRequest;
import com.ecommerce.ecommerce.dto.AdminSummaryResponse;
import com.ecommerce.ecommerce.dto.AdminUpdateProductRequest;
import com.ecommerce.ecommerce.dto.AdminUpdateRoleRequest;
import com.ecommerce.ecommerce.dto.AdminUserResponse;
import com.ecommerce.ecommerce.dto.ProductResponse;
import com.ecommerce.ecommerce.repository.AppUserRepository;
import com.ecommerce.ecommerce.repository.ProductRepository;
import com.ecommerce.ecommerce.repository.PricingRecommendationRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AdminService {
    private final AppUserRepository users;
    private final ProductRepository products;
    private final PricingRecommendationRepository recommendations;

    public AdminService(
            AppUserRepository users,
            ProductRepository products,
            PricingRecommendationRepository recommendations
    ) {
        this.users = users;
        this.products = products;
        this.recommendations = recommendations;
    }

    @Transactional(readOnly = true)
    public AdminSummaryResponse summary() {
        var productList = products.findAll();
        var recommendationList = recommendations.findAll();
        var catalogValue = productList.stream()
                .map(product -> product.getPrice().multiply(BigDecimal.valueOf(product.getStock())))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
        var averageDemand = productList.stream()
                .mapToInt(product -> product.getDemandIndex())
                .average()
                .orElse(0);

        return new AdminSummaryResponse(
                users.count(),
                productList.size(),
                recommendationList.size(),
                countStatus(recommendationList, RecommendationStatus.PENDING),
                countStatus(recommendationList, RecommendationStatus.APPROVED),
                countStatus(recommendationList, RecommendationStatus.OVERRIDDEN),
                catalogValue,
                Math.round(averageDemand * 10.0) / 10.0,
                List.of(
                        "Admin panel controls roles and operational catalog signals.",
                        "Product edits immediately affect catalog filters and analytics inputs.",
                        "Pricing approval actions are stored in decision history."
                )
        );
    }

    @Transactional(readOnly = true)
    public List<AdminUserResponse> users() {
        return users.findAll().stream()
                .sorted(Comparator.comparing(AppUser -> AppUser.getCreatedAt()))
                .map(AdminUserResponse::from)
                .toList();
    }

    @Transactional
    public AdminUserResponse updateRole(Long userId, AdminUpdateRoleRequest request) {
        var user = users.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found."));
        user.setRole(request.role());
        return AdminUserResponse.from(user);
    }

    @Transactional
    public ProductResponse createProduct(AdminCreateProductRequest request) {
        var sku = request.sku().trim().toUpperCase();
        if (products.findBySku(sku).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Product with this SKU already exists.");
        }

        var product = products.save(new Product(
                sku,
                request.name().trim(),
                request.category().trim(),
                request.price().setScale(2, RoundingMode.HALF_UP),
                request.stock(),
                request.rating(),
                request.reviews(),
                request.demandIndex(),
                request.image().trim(),
                request.description().trim()
        ));

        return ProductResponse.from(product);
    }

    @Transactional
    public ProductResponse updateProduct(String sku, AdminUpdateProductRequest request) {
        var product = products.findBySku(sku)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found."));

        if (request.price() != null) {
            product.setPrice(request.price().setScale(2, RoundingMode.HALF_UP));
        }
        if (request.stock() != null) {
            product.setStock(request.stock());
        }
        if (request.demandIndex() != null) {
            product.setDemandIndex(request.demandIndex());
        }

        return ProductResponse.from(product);
    }

    private long countStatus(List<com.ecommerce.ecommerce.domain.PricingRecommendation> items, RecommendationStatus status) {
        return items.stream().filter(item -> item.getStatus() == status).count();
    }
}
