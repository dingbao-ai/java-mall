package com.javamall.trade.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.javamall.common.exception.BizException;
import com.javamall.product.entity.Sku;
import com.javamall.product.entity.SkuStock;
import com.javamall.product.entity.Spu;
import com.javamall.product.service.InventoryService;
import com.javamall.product.service.ProductService;
import com.javamall.trade.entity.CartItem;
import com.javamall.trade.mapper.CartItemMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class CartService {
    private final CartItemMapper cartItemMapper;
    private final ProductService productService;
    private final InventoryService inventoryService;

    public CartService(CartItemMapper cartItemMapper, ProductService productService, InventoryService inventoryService) {
        this.cartItemMapper = cartItemMapper;
        this.productService = productService;
        this.inventoryService = inventoryService;
    }

    public record CartItemView(
            Long id,
            Long skuId,
            Long spuId,
            String spuTitle,
            String specLabel,
            String skuCode,
            String imageUrl,
            Long officialPrice,
            Long unitPrice,
            Integer qty,
            Long subtotal,
            Integer availableStock,
            Boolean checked
    ) {}

    public List<CartItemView> listCart(Long memberId) {
        List<CartItem> items = cartItemMapper.selectList(
                new LambdaQueryWrapper<CartItem>()
                        .eq(CartItem::getMemberId, memberId)
                        .orderByDesc(CartItem::getUpdatedAt)
        );
        if (items.isEmpty()) {
            return List.of();
        }
        Map<Long, SkuStock> stockMap = inventoryService.getStockMap(items.stream().map(CartItem::getSkuId).toList());
        List<CartItemView> result = new ArrayList<>();
        for (CartItem item : items) {
            try {
                Sku sku = productService.getSkuOrThrow(item.getSkuId());
                Spu spu = productService.getSpuOrThrow(sku.getSpuId());
                SkuStock st = stockMap.get(sku.getId());
                int avail = st != null ? st.getAvailableStock() : 0;
                result.add(new CartItemView(
                        item.getId(),
                        sku.getId(),
                        spu.getId(),
                        spu.getTitle(),
                        sku.getSpecLabel(),
                        sku.getSkuCode(),
                        sku.getImageUrl() != null ? sku.getImageUrl() : spu.getCoverImage(),
                        sku.getOfficialPrice(),
                        sku.getPrice(),
                        item.getQty(),
                        sku.getPrice() * item.getQty(),
                        avail,
                        Boolean.TRUE.equals(item.getChecked())
                ));
            } catch (BizException ignored) {
                // Skip discontinued SKU
            }
        }
        return result;
    }

    @Transactional(rollbackFor = Exception.class)
    public void addItem(Long memberId, Long skuId, int qty) {
        if (qty <= 0 || qty > 20) {
            throw new BizException("单次购买数量需在 1~20 件之间");
        }
        productService.getSkuOrThrow(skuId);
        SkuStock stock = inventoryService.getBySkuId(skuId);
        if (stock == null || stock.getAvailableStock() < qty) {
            throw new BizException(409, "当前库存不足");
        }
        CartItem existing = cartItemMapper.selectOne(
                new LambdaQueryWrapper<CartItem>()
                        .eq(CartItem::getMemberId, memberId)
                        .eq(CartItem::getSkuId, skuId)
        );
        if (existing != null) {
            int nextQty = Math.min(20, existing.getQty() + qty);
            existing.setQty(nextQty);
            existing.setChecked(true);
            existing.setUpdatedAt(OffsetDateTime.now());
            cartItemMapper.updateById(existing);
        } else {
            CartItem item = new CartItem();
            item.setMemberId(memberId);
            item.setSkuId(skuId);
            item.setQty(qty);
            item.setChecked(true);
            item.setUpdatedAt(OffsetDateTime.now());
            cartItemMapper.insert(item);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateItem(Long memberId, Long skuId, Integer qty, Boolean checked) {
        CartItem existing = cartItemMapper.selectOne(
                new LambdaQueryWrapper<CartItem>()
                        .eq(CartItem::getMemberId, memberId)
                        .eq(CartItem::getSkuId, skuId)
        );
        if (existing == null) {
            throw new BizException(404, "购物袋中无此商品");
        }
        if (qty != null) {
            if (qty <= 0) {
                cartItemMapper.deleteById(existing.getId());
                return;
            }
            if (qty > 20) {
                throw new BizException("单款限购 20 件");
            }
            existing.setQty(qty);
        }
        if (checked != null) {
            existing.setChecked(checked);
        }
        existing.setUpdatedAt(OffsetDateTime.now());
        cartItemMapper.updateById(existing);
    }

    @Transactional(rollbackFor = Exception.class)
    public void removeItem(Long memberId, Long skuId) {
        cartItemMapper.delete(new LambdaQueryWrapper<CartItem>()
                .eq(CartItem::getMemberId, memberId)
                .eq(CartItem::getSkuId, skuId));
    }

    @Transactional(rollbackFor = Exception.class)
    public void removeChecked(Long memberId, List<Long> skuIds) {
        if (skuIds == null || skuIds.isEmpty()) return;
        cartItemMapper.delete(new LambdaQueryWrapper<CartItem>()
                .eq(CartItem::getMemberId, memberId)
                .in(CartItem::getSkuId, skuIds));
    }
}
