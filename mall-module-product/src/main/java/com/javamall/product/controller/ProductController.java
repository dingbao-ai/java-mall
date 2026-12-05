package com.javamall.product.controller;

import com.javamall.common.api.Result;
import com.javamall.common.auth.TokenService;
import com.javamall.product.entity.Category;
import com.javamall.product.entity.Sku;
import com.javamall.product.service.ProductService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
public class ProductController {
    private final ProductService productService;
    private final TokenService tokenService;

    public ProductController(ProductService productService, TokenService tokenService) {
        this.productService = productService;
        this.tokenService = tokenService;
    }

    @GetMapping("/api/v1/categories")
    public Result<List<Category>> categories() {
        return Result.ok(productService.listCategories());
    }

    @GetMapping("/api/v1/products")
    public Result<List<ProductService.SpuSummaryView>> products(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false, defaultValue = "default") String sort) {
        return Result.ok(productService.searchProducts(categoryId, keyword, sort));
    }

    @GetMapping("/api/v1/products/{spuId}")
    public Result<ProductService.SpuDetailView> detail(@PathVariable Long spuId) {
        return Result.ok(productService.getDetail(spuId));
    }

    @GetMapping("/admin-api/v1/skus")
    public Result<List<Map<String, Object>>> adminListSkus(
            @RequestHeader(value = "Authorization", required = false) String auth) {
        tokenService.requireAdmin(auth);
        return Result.ok(productService.listAllSkusForAdmin());
    }

    public record UpdateSkuReq(Long officialPrice, Long price, Integer totalStock) {}

    @PatchMapping("/admin-api/v1/skus/{skuId}")
    public Result<Sku> adminUpdateSku(
            @RequestHeader(value = "Authorization", required = false) String auth,
            @PathVariable Long skuId,
            @RequestBody UpdateSkuReq req) {
        tokenService.requireAdmin(auth);
        return Result.ok(productService.updateSkuPricingAndStock(skuId, req.officialPrice(), req.price(), req.totalStock()));
    }

    public record GlobalMarkupReq(int markupPercent) {}

    @PostMapping("/admin-api/v1/pricing/apply-markup")
    public Result<Map<String, Object>> adminApplyMarkup(
            @RequestHeader(value = "Authorization", required = false) String auth,
            @RequestBody GlobalMarkupReq req) {
        tokenService.requireAdmin(auth);
        int count = productService.applyGlobalMarkupPercent(req.markupPercent());
        return Result.ok(Map.of("updatedSkuCount", count, "markupPercent", req.markupPercent()));
    }
}
