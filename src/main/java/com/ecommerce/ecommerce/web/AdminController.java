package com.ecommerce.ecommerce.web;

import com.ecommerce.ecommerce.dto.AdminCreateProductRequest;
import com.ecommerce.ecommerce.dto.AdminSummaryResponse;
import com.ecommerce.ecommerce.dto.AdminUpdateProductRequest;
import com.ecommerce.ecommerce.dto.AdminUpdateRoleRequest;
import com.ecommerce.ecommerce.dto.AdminUserResponse;
import com.ecommerce.ecommerce.dto.ProductResponse;
import com.ecommerce.ecommerce.service.AdminService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/summary")
    public AdminSummaryResponse summary() {
        return adminService.summary();
    }

    @GetMapping("/users")
    public List<AdminUserResponse> users() {
        return adminService.users();
    }

    @PatchMapping("/users/{userId}/role")
    public AdminUserResponse updateRole(
            @PathVariable Long userId,
            @Valid @RequestBody AdminUpdateRoleRequest request
    ) {
        return adminService.updateRole(userId, request);
    }

    @PatchMapping("/products/{sku}")
    public ProductResponse updateProduct(
            @PathVariable String sku,
            @Valid @RequestBody AdminUpdateProductRequest request
    ) {
        return adminService.updateProduct(sku, request);
    }

    @PostMapping("/products")
    public ProductResponse createProduct(@Valid @RequestBody AdminCreateProductRequest request) {
        return adminService.createProduct(request);
    }
}
