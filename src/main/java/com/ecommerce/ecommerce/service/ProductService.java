package com.ecommerce.ecommerce.service;

import com.ecommerce.ecommerce.dto.ProductResponse;
import com.ecommerce.ecommerce.repository.ProductRepository;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductService {
    private final ProductRepository products;

    public ProductService(ProductRepository products) {
        this.products = products;
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> allProducts() {
        return products.findAll().stream()
                .sorted(Comparator.comparingInt(product -> Integer.parseInt(product.getSku().replace("SKU-", ""))))
                .map(ProductResponse::from)
                .toList();
    }
}
