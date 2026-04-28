package com.ecommerce.ecommerce.config;

import com.ecommerce.ecommerce.domain.AppUser;
import com.ecommerce.ecommerce.domain.PricingRecommendation;
import com.ecommerce.ecommerce.domain.Product;
import com.ecommerce.ecommerce.repository.AppUserRepository;
import com.ecommerce.ecommerce.repository.PricingRecommendationRepository;
import com.ecommerce.ecommerce.repository.ProductRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataSeeder {
    @Value("${app.seed.demo.name}")
    private String demoName;

    @Value("${app.seed.demo.email}")
    private String demoEmail;

    @Value("${app.seed.demo.password}")
    private String demoPassword;

    @Value("${app.seed.demo.role}")
    private String demoRole;

    @Value("${app.seed.admin.name}")
    private String adminName;

    @Value("${app.seed.admin.email}")
    private String adminEmail;

    @Value("${app.seed.admin.password}")
    private String adminPassword;

    @Value("${app.seed.admin.role}")
    private String adminRole;

    @Bean
    CommandLineRunner seedData(
            AppUserRepository users,
            ProductRepository products,
            PricingRecommendationRepository recommendations,
            PasswordEncoder passwordEncoder
    ) {
        return args -> {
            createUserIfMissing(users, passwordEncoder, demoName, demoEmail, demoPassword, demoRole);
            createUserIfMissing(users, passwordEncoder, adminName, adminEmail, adminPassword, adminRole);

            if (products.count() == 0) {
                products.saveAll(seedProducts());
            }

            if (recommendations.count() == 0) {
                recommendations.saveAll(List.of(
                        new PricingRecommendation(products.findBySku("SKU-1042").orElseThrow(), BigDecimal.valueOf(84), -1.43, 94),
                        new PricingRecommendation(products.findBySku("SKU-1031").orElseThrow(), BigDecimal.valueOf(379), -1.12, 91),
                        new PricingRecommendation(products.findBySku("SKU-2209").orElseThrow(), BigDecimal.valueOf(255), -0.94, 89),
                        new PricingRecommendation(products.findBySku("SKU-1419").orElseThrow(), BigDecimal.valueOf(124), -1.21, 92),
                        new PricingRecommendation(products.findBySku("SKU-1780").orElseThrow(), BigDecimal.valueOf(154), -0.76, 88)
                ));
            }
        };
    }

    private void createUserIfMissing(
            AppUserRepository users,
            PasswordEncoder passwordEncoder,
            String name,
            String email,
            String password,
            String role
    ) {
        if (!users.existsByEmail(email)) {
            users.save(new AppUser(name, email, passwordEncoder.encode(password), role));
        }
    }

    private List<Product> seedProducts() {
        return List.of(
                new Product(
                        "SKU-1042",
                        "Aurora Wireless Earbuds",
                        "Audio",
                        BigDecimal.valueOf(89),
                        64,
                        4.7,
                        218,
                        86,
                        "https://images.unsplash.com/photo-1583394838336-acd977736f90?auto=format&fit=crop&w=900&q=80",
                        "Compact earbuds with adaptive noise control and 30h battery life."
                ),
                new Product(
                        "SKU-1022",
                        "Northline Smart Bottle",
                        "Lifestyle",
                        BigDecimal.valueOf(42),
                        113,
                        4.5,
                        163,
                        74,
                        "https://images.unsplash.com/photo-1523362628745-0c100150b504?auto=format&fit=crop&w=900&q=80",
                        "Temperature tracking bottle with hydration reminders."
                ),
                new Product(
                        "SKU-1031",
                        "Vista 27\" 4K Display",
                        "Monitors",
                        BigDecimal.valueOf(369),
                        21,
                        4.9,
                        112,
                        93,
                        "https://images.unsplash.com/photo-1527443224154-c4a3942d3acf?auto=format&fit=crop&w=900&q=80",
                        "Crisp 4K panel for design teams and high-end office setups."
                ),
                new Product(
                        "SKU-1104",
                        "Nova Mechanical Keyboard",
                        "Accessories",
                        BigDecimal.valueOf(119),
                        47,
                        4.6,
                        181,
                        82,
                        "https://images.unsplash.com/photo-1618384887929-16ec33fab9ef?auto=format&fit=crop&w=900&q=80",
                        "Low-profile mechanical keys with hot-swap support."
                ),
                new Product(
                        "SKU-1419",
                        "Pulse Fitness Band",
                        "Wearables",
                        BigDecimal.valueOf(129),
                        76,
                        4.4,
                        204,
                        78,
                        "https://images.unsplash.com/photo-1575311373937-040b8e1fd5b6?auto=format&fit=crop&w=900&q=80",
                        "Health tracking and guided workouts in a lightweight design."
                ),
                new Product(
                        "SKU-1206",
                        "Arc Desk Lamp Pro",
                        "Home",
                        BigDecimal.valueOf(68),
                        90,
                        4.3,
                        97,
                        71,
                        "https://images.unsplash.com/photo-1532323544230-7191fd51bc1b?auto=format&fit=crop&w=900&q=80",
                        "Warm/cool light modes optimized for long evening sessions."
                ),
                new Product(
                        "SKU-2209",
                        "Atlas Office Chair",
                        "Furniture",
                        BigDecimal.valueOf(259),
                        32,
                        4.8,
                        136,
                        88,
                        "https://images.unsplash.com/photo-1596162954151-cdcb4c0f70a8?auto=format&fit=crop&w=900&q=80",
                        "Ergonomic lumbar support with breathable mesh back."
                ),
                new Product(
                        "SKU-1780",
                        "Orbit Portable SSD 1TB",
                        "Storage",
                        BigDecimal.valueOf(149),
                        54,
                        4.7,
                        144,
                        84,
                        "https://images.unsplash.com/photo-1597852074816-d933c7d2b988?auto=format&fit=crop&w=900&q=80",
                        "High-speed external SSD for creators and remote teams."
                ),
                new Product(
                        "SKU-1510",
                        "Elm Smart Speaker Mini",
                        "Audio",
                        BigDecimal.valueOf(99),
                        41,
                        4.6,
                        121,
                        80,
                        "https://images.unsplash.com/photo-1546435770-a3e426bf472b?auto=format&fit=crop&w=900&q=80",
                        "Voice-controlled assistant speaker for modern home routines."
                ),
                new Product(
                        "SKU-1310",
                        "Luma Ring Light",
                        "Accessories",
                        BigDecimal.valueOf(58),
                        87,
                        4.5,
                        169,
                        77,
                        "https://images.unsplash.com/photo-1521572267360-ee0c2909d518?auto=format&fit=crop&w=900&q=80",
                        "Soft studio lighting for meetings, streams and product shoots."
                ),
                new Product(
                        "SKU-1511",
                        "Terra Ceramic Mug Set",
                        "Home",
                        BigDecimal.valueOf(34),
                        120,
                        4.2,
                        82,
                        66,
                        "https://images.unsplash.com/photo-1514228742587-6b1558fcf93a?auto=format&fit=crop&w=900&q=80",
                        "Minimal matte finish mugs designed for everyday comfort."
                ),
                new Product(
                        "SKU-1812",
                        "Milo Convertible Backpack",
                        "Lifestyle",
                        BigDecimal.valueOf(92),
                        52,
                        4.6,
                        111,
                        79,
                        "https://images.unsplash.com/photo-1553062407-98eeb64c6a62?auto=format&fit=crop&w=900&q=80",
                        "Urban commute backpack with modular compartments."
                )
        );
    }
}
