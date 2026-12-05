package com.javamall.product.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.javamall.common.exception.BizException;
import com.javamall.product.entity.SkuStock;
import com.javamall.product.entity.StockLockLog;
import com.javamall.product.mapper.SkuStockMapper;
import com.javamall.product.mapper.StockLockLogMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class InventoryService {
    private final SkuStockMapper stockMapper;
    private final StockLockLogMapper lockLogMapper;

    public InventoryService(SkuStockMapper stockMapper, StockLockLogMapper lockLogMapper) {
        this.stockMapper = stockMapper;
        this.lockLogMapper = lockLogMapper;
    }

    public Map<Long, SkuStock> getStockMap(List<Long> skuIds) {
        if (skuIds == null || skuIds.isEmpty()) {
            return Map.of();
        }
        return stockMapper.selectList(new LambdaQueryWrapper<SkuStock>().in(SkuStock::getSkuId, skuIds))
                .stream()
                .collect(Collectors.toMap(SkuStock::getSkuId, s -> s, (a, b) -> a));
    }

    public SkuStock getBySkuId(Long skuId) {
        return stockMapper.selectOne(new LambdaQueryWrapper<SkuStock>().eq(SkuStock::getSkuId, skuId));
    }

    @Transactional(rollbackFor = Exception.class)
    public void lockForOrder(String orderNo, Long skuId, int qty, String skuLabel) {
        int updated = stockMapper.lockStock(skuId, qty);
        if (updated == 0) {
            throw new BizException(409, "库存不足：" + skuLabel);
        }
        StockLockLog log = new StockLockLog();
        log.setOrderNo(orderNo);
        log.setSkuId(skuId);
        log.setQty(qty);
        log.setStatus("LOCKED");
        log.setCreatedAt(OffsetDateTime.now());
        lockLogMapper.insert(log);
    }

    @Transactional(rollbackFor = Exception.class)
    public void confirmDeductForOrder(String orderNo) {
        List<StockLockLog> logs = lockLogMapper.selectList(
                new LambdaQueryWrapper<StockLockLog>()
                        .eq(StockLockLog::getOrderNo, orderNo)
                        .eq(StockLockLog::getStatus, "LOCKED")
        );
        for (StockLockLog l : logs) {
            int moved = lockLogMapper.transitionStatus(orderNo, l.getSkuId(), "LOCKED", "DEDUCTED");
            if (moved == 1) {
                stockMapper.deductLockedStock(l.getSkuId(), l.getQty());
            }
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void releaseForOrder(String orderNo) {
        List<StockLockLog> logs = lockLogMapper.selectList(
                new LambdaQueryWrapper<StockLockLog>()
                        .eq(StockLockLog::getOrderNo, orderNo)
                        .eq(StockLockLog::getStatus, "LOCKED")
        );
        for (StockLockLog l : logs) {
            int moved = lockLogMapper.transitionStatus(orderNo, l.getSkuId(), "LOCKED", "RELEASED");
            if (moved == 1) {
                stockMapper.releaseLockedStock(l.getSkuId(), l.getQty());
            }
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void restoreAfterRefund(Long skuId, int qty) {
        stockMapper.restoreStock(skuId, qty);
    }

    @Transactional(rollbackFor = Exception.class)
    public SkuStock updateTotalStock(Long skuId, int newTotalStock) {
        SkuStock stock = getBySkuId(skuId);
        if (stock == null) {
            throw new BizException(404, "未找到该 SKU 库存记录");
        }
        if (newTotalStock < stock.getLockedStock()) {
            throw new BizException(400, "总库存不能小于当前已锁定库存(" + stock.getLockedStock() + ")");
        }
        stock.setTotalStock(newTotalStock);
        stock.setVersion(stock.getVersion() + 1);
        stockMapper.updateById(stock);
        return stock;
    }
}
