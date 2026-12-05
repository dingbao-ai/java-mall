package com.javamall.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI javaMallOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Java Mall Open-Source E-Commerce API")
                        .version("1.0.0")
                        .description("JDK 21 + Spring Boot 3 + MyBatis-Plus + PostgreSQL + Redis — Apple 2026 Flagship Launch Edition (+10% Official Pricing)"));
    }
}
