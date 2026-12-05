package com.javamall.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.tags.Tag;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {
    public static final String BEARER_SCHEME = "bearerAuth";

    @Bean
    public OpenAPI javaMallOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Java Mall REST API")
                        .version("1.0.0")
                        .description("Modern open-source Java 21 + Spring Boot 3.4 e-commerce platform API. "
                                + "All monetary amounts are denominated in integer RMB cents (BIGINT). "
                                + "Apple 2026 official lineup is transparently priced at Official Price + 10%.")
                        .contact(new Contact().name("Java Mall Open Source").url("https://github.com/dingbao-ai/java-mall"))
                        .license(new License().name("Apache License 2.0").url("https://www.apache.org/licenses/LICENSE-2.0")))
                .servers(List.of(
                        new Server().url("https://javamall.cc.cd").description("Live Production Demo"),
                        new Server().url("http://127.0.0.1:8080").description("Local Development")
                ))
                .components(new Components().addSecuritySchemes(BEARER_SCHEME, new SecurityScheme()
                        .name(BEARER_SCHEME)
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("Token")
                        .description("Obtain a session token via POST /api/v1/auth/login and pass it as: Authorization: Bearer <token>")))
                .tags(List.of(
                        new Tag().name("Catalog").description("Product categories, Apple 2026 SPUs, multi-spec SKUs & real-time available stock"),
                        new Tag().name("Auth & Member").description("Member registration, BCrypt login/logout, profile & shipping addresses"),
                        new Tag().name("Shopping Bag").description("Persistent server-side shopping bag CRUD & selection state"),
                        new Tag().name("Coupons").description("Launch voucher templates, idempotent claiming & member voucher wallet"),
                        new Tag().name("Orders & Payment").description("Zero-trust order preview, proportional coupon allocation, atomic stock lock & idempotent sandbox payment"),
                        new Tag().name("After-Sales").description("Line-item refund applications calculated strictly from apportioned paid amounts"),
                        new Tag().name("Merchant Admin").description("Admin-only GMV dashboard, order fulfillment, refund approvals, stock restock & storewide markup pricing")
                ));
    }
}
