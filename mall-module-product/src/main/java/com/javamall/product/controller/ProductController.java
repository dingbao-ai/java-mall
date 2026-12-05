package com.javamall.product.controller;

import com.javamall.common.api.Result;
import com.javamall.common.auth.TokenService;
import com.javamall.product.entity.Category;
import com.javamall.product.entity.Sku;
import com.javamall.product.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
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

    @Operation(tags = {"Catalog"}, summary = "List active categories", description = "Returns all 7 active Apple product categories ordered by sort priority.")
    @GetMapping("/api/v1/categories")
    public Result<List<Category>> categories() {
        return Result.ok(productService.listCategories());
    }

    @Operation(tags = {"Catalog"}, summary = "Search & list SPU products", description = "Filter by categoryId and keyword, and sort by default, sales, price_asc, or price_desc. Prices are returned in integer RMB cents (+10% over Apple China official price).")
    @GetMapping("/api/v1/products")
    public Result<List<ProductService.SpuSummaryView>> products(
            @Parameter(description = "Optional category ID (1=iPhone, 2=Mac, 3=iPad, 4=Watch, 5=Vision, 6=Audio, 7=Accessories)") @RequestParam(required = false) Long categoryId,
            @Parameter(description = "Optional search keyword matching title, subtitle, or highlights") @RequestParam(required = false) String keyword,
            @Parameter(description = "Sort order: default | sales | price_asc | price_desc") @RequestParam(required = false, defaultValue = "default") String sort) {
        return Result.ok(productService.searchProducts(categoryId, keyword, sort));
    }

    @Operation(tags = {"Catalog"}, summary = "Get SPU detail & all SKUs", description = "Returns full product description, highlights, and every SKU configuration with official price, +10% store price, and real-time available/locked stock.")
    @GetMapping("/api/v1/products/{spuId}")
    public Result<ProductService.SpuDetailView> detail(
            @Parameter(description = "SPU ID (e.g. 101 for iPhone Duo, 103 for iPhone 18 Pro, 201 for MacBook Pro 14 M6)") @PathVariable Long spuId) {
        return Result.ok(productService.getDetail(spuId));
    }

    @Operation(tags = {"Merchant Admin"}, summary = "List all SKUs with stock & pricing", description = "Admin endpoint returning all 70 SKUs with official price, selling price, total/locked/available stock.", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping("/admin-api/v1/skus")
    public Result<List<Map<String, Object>>> adminListSkus(
            @Parameter(hidden = true) @RequestHeader(value = "Authorization", required = false) String auth) {
        tokenService.requireAdmin(auth);
        return Result.ok(productService.listAllSkusForAdmin());
    }

    public record UpdateSkuReq(Long officialPrice, Long price, Integer totalStock) {}

    @Operation(tags = {"Merchant Admin"}, summary = "Update SKU price or restock inventory", description = "Admin endpoint to adjust a single SKU's officialPrice, price (cents), or totalStock.", security = @SecurityRequirement(name = "bearerAuth"))
    @PatchMapping("/admin-api/v1/skus/{skuId}")
    public Result<Sku> adminUpdateSku(
            @Parameter(hidden = true) @RequestHeader(value = "Authorization", required = false) String auth,
            @Parameter(description = "SKU ID") @PathVariable Long skuId,
            @RequestBody UpdateSkuReq req) {
        tokenService.requireAdmin(auth);
        return Result.ok(productService.updateSkuPricingAndStock(skuId, req.officialPrice(), req.price(), req.totalStock()));
    }

    public record GlobalMarkupReq(int markupPercent) {}

    @Operation(tags = {"Merchant Admin"}, summary = "Recalculate storewide official markup %", description = "Batch recalculates every SKU selling price as ROUND(officialPrice * (100 + markupPercent) / 100) and syncs SPU min prices.", security = @SecurityRequirement(name = "bearerAuth"))
    @PostMapping("/admin-api/v1/pricing/apply-markup")
    public Result<Map<String, Object>> adminApplyMarkup(
            @Parameter(hidden = true) @RequestHeader(value = "Authorization", required = false) String auth,
            @RequestBody GlobalMarkupReq req) {
        tokenService.requireAdmin(auth);
        int count = productService.applyGlobalMarkupPercent(req.markupPercent());
        return Result.ok(Map.of("updatedSkuCount", count, "markupPercent", req.markupPercent()));
    }
}
