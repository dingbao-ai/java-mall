package com.javamall.config;

import io.swagger.v3.oas.annotations.Hidden;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Hidden
@Controller
public class ApiDocsRouteController {

    @GetMapping({"/docs", "/api-docs", "/developers"})
    public String developerPortal() {
        return "forward:/api-docs.html";
    }

    @GetMapping({"/swagger-ui.html", "/swagger-ui", "/swagger-ui/", "/swagger-ui/index.html"})
    public String redirectLegacySwagger() {
        return "redirect:/docs";
    }

    @GetMapping("/openapi.json")
    public String openApiSpecJson() {
        return "forward:/v3/api-docs";
    }
}
