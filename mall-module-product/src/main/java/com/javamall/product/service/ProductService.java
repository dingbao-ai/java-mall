package com.javamall.product.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.javamall.common.exception.BizException;
import com.javamall.common.util.MoneyUtil;
import com.javamall.product.entity.Category;
import com.javamall.product.entity.Sku;
import com.javamall.product.entity.SkuStock;
import com.javamall.product.entity.Spu;
import com.javamall.product.mapper.CategoryMapper;
import com.javamall.product.mapper.SkuMapper;
import com.javamall.product.mapper.SpuMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ProductService {
    private final CategoryMapper categoryMapper;
    private final SpuMapper spuMapper;
    private final SkuMapper skuMapper;
    private final InventoryService inventoryService;

    public ProductService(CategoryMapper categoryMapper, SpuMapper spuMapper, SkuMapper skuMapper, InventoryService inventoryService) {
        this.categoryMapper = categoryMapper;
        this.spuMapper = spuMapper;
        this.skuMapper = skuMapper;
        this.inventoryService = inventoryService;
    }

    public record SkuView(
            Long id,
            Long spuId,
            String skuCode,
            String specLabel,
            String specJson,
            Long officialPrice,
            Long price,
            String imageUrl,
            Integer totalStock,
            Integer lockedStock,
            Integer availableStock,
            String status
    ) {}

    public record SpuSummaryView(
            Long id,
            Long categoryId,
            String categoryName,
            String title,
            String subTitle,
            String badge,
            String coverImage,
            Long officialMinPrice,
            Long minPrice,
            Integer salesCount,
            Integer totalAvailableStock,
            Integer skuCount
    ) {}

    public record SpuDetailView(
            Spu spu,
            String categoryName,
            List<SkuView> skus
    ) {}

    public List<Category> listCategories() {
        return categoryMapper.selectList(
                new LambdaQueryWrapper<Category>()
                        .eq(Category::getStatus, "ACTIVE")
                        .orderByAsc(Category::getSortOrder)
        );
    }

    public List<SpuSummaryView> searchProducts(Long categoryId, String keyword, String sort) {
        LambdaQueryWrapper<Spu> qw = new LambdaQueryWrapper<Spu>().eq(Spu::getStatus, "ON_SALE");
        if (categoryId != null) {
            qw.eq(Spu::getCategoryId, categoryId);
        }
        if (keyword != null && !keyword.isBlank()) {
            String k = keyword.trim();
            qw.and(w -> w.apply("LOWER(title) LIKE LOWER({0})", "%" + k + "%")
                    .or().apply("LOWER(sub_title) LIKE LOWER({0})", "%" + k + "%")
                    .or().apply("LOWER(highlights) LIKE LOWER({0})", "%" + k + "%"));
        }
        if ("price_asc".equals(sort)) {
            qw.orderByAsc(Spu::getMinPrice);
        } else if ("price_desc".equals(sort)) {
            qw.orderByDesc(Spu::getMinPrice);
        } else if ("sales".equals(sort)) {
            qw.orderByDesc(Spu::getSalesCount);
        } else {
            qw.orderByAsc(Spu::getSortOrder).orderByAsc(Spu::getId);
        }

        List<Spu> spus = spuMapper.selectList(qw);
        if (spus.isEmpty()) {
            return List.of();
        }
        Map<Long, String> catNames = listCategories().stream()
                .collect(Collectors.toMap(Category::getId, Category::getName, (a, b) -> a));

        List<Long> spuIds = spus.stream().map(Spu::getId).toList();
        List<Sku> allSkus = skuMapper.selectList(new LambdaQueryWrapper<Sku>().in(Sku::getSpuId, spuIds));
        Map<Long, SkuStock> stockMap = inventoryService.getStockMap(allSkus.stream().map(Sku::getId).toList());
        Map<Long, List<Sku>> skusBySpu = allSkus.stream().collect(Collectors.groupingBy(Sku::getSpuId));

        return spus.stream().map(spu -> {
            List<Sku> skus = skusBySpu.getOrDefault(spu.getId(), List.of());
            int avail = skus.stream()
                    .mapToInt(s -> stockMap.containsKey(s.getId()) ? stockMap.get(s.getId()).getAvailableStock() : 0)
                    .sum();
            return new SpuSummaryView(
                    spu.getId(),
                    spu.getCategoryId(),
                    catNames.getOrDefault(spu.getCategoryId(), ""),
                    spu.getTitle(),
                    spu.getSubTitle(),
                    spu.getBadge(),
                    spu.getCoverImage(),
                    spu.getOfficialMinPrice(),
                    spu.getMinPrice(),
                    spu.getSalesCount(),
                    avail,
                    skus.size()
            );
        }).toList();
    }

    public SpuDetailView getDetail(Long spuId) {
        Spu spu = spuMapper.selectById(spuId);
        if (spu == null) {
            throw new BizException(404, "商品不存在");
        }
        Category cat = categoryMapper.selectById(spu.getCategoryId());
        List<Sku> skus = skuMapper.selectList(
                new LambdaQueryWrapper<Sku>().eq(Sku::getSpuId, spuId).orderByAsc(Sku::getPrice).orderByAsc(Sku::getId)
        );
        Map<Long, SkuStock> stockMap = inventoryService.getStockMap(skus.stream().map(Sku::getId).toList());
        List<SkuView> skuViews = skus.stream().map(s -> {
            SkuStock st = stockMap.get(s.getId());
            return new SkuView(
                    s.getId(),
                    s.getSpuId(),
                    s.getSkuCode(),
                    s.getSpecLabel(),
                    s.getSpecJson(),
                    s.getOfficialPrice(),
                    s.getPrice(),
                    s.getImageUrl() != null ? s.getImageUrl() : spu.getCoverImage(),
                    st != null ? st.getTotalStock() : 0,
                    st != null ? st.getLockedStock() : 0,
                    st != null ? st.getAvailableStock() : 0,
                    s.getStatus()
            );
        }).toList();
        return new SpuDetailView(spu, cat != null ? cat.getName() : "", skuViews);
    }

    public Sku getSkuOrThrow(Long skuId) {
        Sku sku = skuMapper.selectById(skuId);
        if (sku == null || !"ON_SALE".equals(sku.getStatus())) {
            throw new BizException(404, "该规格商品不存在或已下架");
        }
        return sku;
    }

    public Spu getSpuOrThrow(Long spuId) {
        Spu spu = spuMapper.selectById(spuId);
        if (spu == null) {
            throw new BizException(404, "商品不存在");
        }
        return spu;
    }

    public void incrementSpuSales(Long spuId, int qty) {
        spuMapper.incrementSales(spuId, qty);
    }

    public List<Map<String, Object>> listAllSkusForAdmin() {
        List<Spu> spus = spuMapper.selectList(new LambdaQueryWrapper<Spu>().orderByAsc(Spu::getSortOrder).orderByAsc(Spu::getId));
        Map<Long, Spu> spuMap = spus.stream().collect(Collectors.toMap(Spu::getId, s -> s));
        List<Sku> skus = skuMapper.selectList(new LambdaQueryWrapper<Sku>().orderByAsc(Sku::getSpuId).orderByAsc(Sku::getId));
        Map<Long, SkuStock> stockMap = inventoryService.getStockMap(skus.stream().map(Sku::getId).toList());
        return skus.stream().map(s -> {
            Spu spu = spuMap.get(s.getId() != null ? s.getSpuId() : null);
            SkuStock st = stockMap.get(s.getId());
            return Map.<String, Object>ofEntries(
                    Map.entry("skuId", s.getId()),
                    Map.entry("spuId", s.getSpuId()),
                    Map.entry("spuTitle", spu != null ? spu.getTitle() : ""),
                    Map.entry("skuCode", s.getSkuCode()),
                    Map.entry("specLabel", s.getSpecLabel()),
                    Map.entry("officialPrice", s.getOfficialPrice()),
                    Map.entry("price", s.getPrice()),
                    Map.entry("totalStock", st != null ? st.getTotalStock() : 0),
                    Map.entry("lockedStock", st != null ? st.getLockedStock() : 0),
                    Map.entry("availableStock", st != null ? st.getAvailableStock() : 0),
                    Map.entry("status", s.getStatus())
            );
        }).toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public Sku updateSkuPricingAndStock(Long skuId, Long newOfficialPrice, Long newPrice, Integer newTotalStock) {
        Sku sku = skuMapper.selectById(skuId);
        if (sku == null) {
            throw new BizException(404, "SKU 不存在");
        }
        if (newOfficialPrice != null && newOfficialPrice > 0) {
            sku.setOfficialPrice(newOfficialPrice);
            if (newPrice == null) {
                sku.setPrice(MoneyUtil.applyMarkup(newOfficialPrice, 10));
            }
        }
        if (newPrice != null && newPrice > 0) {
            sku.setPrice(newPrice);
        }
        skuMapper.updateById(sku);
        spuMapper.refreshMinPrices(sku.getSpuId());
        if (newTotalStock != null) {
            inventoryService.updateTotalStock(skuId, newTotalStock);
        }
        return sku;
    }

    @Transactional(rollbackFor = Exception.class)
    public int applyGlobalMarkupPercent(int markupPercent) {
        if (markupPercent < -50 || markupPercent > 200) {
            throw new BizException(400, "加价比例需在 -50% 到 200% 之间");
        }
        List<Sku> skus = skuMapper.selectList(null);
        for (Sku s : skus) {
            s.setPrice(MoneyUtil.applyMarkup(s.getOfficialPrice(), markupPercent));
            skuMapper.updateById(s);
        }
        List<Spu> spus = spuMapper.selectList(null);
        for (Spu spu : spus) {
            spuMapper.refreshMinPrices(spu.getId());
        }
        return skus.size();
    }
}
